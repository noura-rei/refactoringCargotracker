package org.eclipse.cargotracker.coverage;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import org.jacoco.core.data.ExecutionData;
import org.jacoco.core.tools.ExecDumpClient;
import org.jacoco.core.tools.ExecFileLoader;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.core.api.annotation.Observes;
import org.jboss.arquillian.core.spi.EventContext;
import org.jboss.arquillian.core.spi.LoadableExtension;
import org.jboss.arquillian.test.spi.event.suite.AfterClass;

public class PayaraCoverageExtension implements LoadableExtension {
  private static final String SESSION_ID = "payara-micro";
  private static final String APPLICATION_CLASS_PREFIX = "org/eclipse/cargotracker/";

  @Override
  public void register(ExtensionBuilder builder) {
    builder.observer(PayaraCoverageExtension.class);
  }

  public void dumpBeforeUndeploy(@Observes(precedence = 1000) EventContext<AfterClass> context) {
    RuntimeException coverageFailure = null;
    Class<?> testClass = context.getEvent().getTestClass().getJavaClass();
    boolean payaraLaunch = "payara".equals(System.getProperty("arquillian.launch", "payara"));
    if (payaraLaunch && hasDeployment(testClass)) {
      try {
        dumpPayaraData();
      } catch (IOException | RuntimeException e) {
        coverageFailure = new IllegalStateException("Could not collect Payara JaCoCo data", e);
      }
    }

    try {
      context.proceed();
    } catch (Exception e) {
      if (coverageFailure != null) {
        e.addSuppressed(coverageFailure);
      }
      throw new IllegalStateException("Arquillian AfterClass processing failed", e);
    }

    if (coverageFailure != null) {
      throw coverageFailure;
    }
  }

  private static boolean hasDeployment(Class<?> testClass) {
    for (Class<?> type = testClass; type != null; type = type.getSuperclass()) {
      for (Method method : type.getDeclaredMethods()) {
        if (method.isAnnotationPresent(Deployment.class)) {
          return true;
        }
      }
    }
    return false;
  }

  private static void dumpPayaraData() throws IOException {
    String address = requiredProperty("jacoco.payara.address");
    int port = Integer.parseInt(requiredProperty("jacoco.payara.port"));
    File destination = new File(requiredProperty("jacoco.payara.destfile"));

    ExecDumpClient client = new ExecDumpClient();
    client.setRetryCount(10);
    client.setRetryDelay(500);
    client.setReset(true);
    ExecFileLoader dump = client.dump(address, port);

    boolean expectedSession =
        dump.getSessionInfoStore().getInfos().stream()
            .anyMatch(session -> SESSION_ID.equals(session.getId()));
    if (!expectedSession) {
      throw new IOException("JaCoCo dump did not come from the Payara agent");
    }

    boolean applicationHit =
        dump.getExecutionDataStore().getContents().stream()
            .anyMatch(
                (ExecutionData data) ->
                    data.getName().startsWith(APPLICATION_CLASS_PREFIX) && data.hasHits());
    if (!applicationHit) {
      throw new IOException(
          "Payara JaCoCo dump contains no executed CargoTracker application class");
    }

    ExecFileLoader combined = new ExecFileLoader();
    if (destination.isFile() && destination.length() > 0) {
      combined.load(destination);
    }
    dump.getSessionInfoStore().accept(combined.getSessionInfoStore());
    dump.getExecutionDataStore().accept(combined.getExecutionDataStore());
    combined.save(destination, false);

    if (!destination.isFile() || destination.length() == 0) {
      throw new IOException("Payara JaCoCo execution data was not written");
    }
    System.out.printf(
        "Captured Payara JaCoCo data: %s (%d bytes)%n",
        destination.getAbsolutePath(), destination.length());
  }

  private static String requiredProperty(String name) throws IOException {
    String value = System.getProperty(name);
    if (value == null || value.isEmpty()) {
      throw new IOException("Missing system property: " + name);
    }
    return value;
  }
}
