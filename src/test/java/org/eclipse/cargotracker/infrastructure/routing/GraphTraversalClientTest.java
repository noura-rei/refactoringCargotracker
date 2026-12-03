package org.eclipse.cargotracker.infrastructure.routing;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import java.lang.reflect.Field;
import java.util.List;
import java.util.logging.Logger;
import org.eclipse.pathfinder.api.TransitPath;
import org.junit.jupiter.api.Test;

class GraphTraversalClientTest {

  @Test
  void init_andCleanup_createAndCloseConfiguredClient() throws Exception {
    Client client = mock(Client.class);
    WebTarget target = mock(WebTarget.class);
    Logger logger = mock(Logger.class);
    when(client.target("http://routing.test")).thenReturn(target);
    GraphTraversalClient traversalClient = new GraphTraversalClient();
    setField(traversalClient, "graphTraversalUrl", "http://routing.test");
    setField(traversalClient, "logger", logger);

    try (var clientBuilder = mockStatic(ClientBuilder.class)) {
      clientBuilder.when(ClientBuilder::newClient).thenReturn(client);

      traversalClient.init();
      traversalClient.cleanup();

      verify(client).target("http://routing.test");
      verify(client).close();
      verify(logger)
          .log(
              java.util.logging.Level.INFO,
              "Graph traversal URL to be used for the REST client: {0}",
              "http://routing.test");
    }
  }

  @Test
  void findRoutes_withLocations_requestsJsonTransitPaths() throws Exception {
    WebTarget root = mock(WebTarget.class);
    WebTarget originTarget = mock(WebTarget.class);
    WebTarget destinationTarget = mock(WebTarget.class);
    Invocation.Builder request = mock(Invocation.Builder.class);
    List<TransitPath> paths = List.of(new TransitPath());
    when(root.queryParam("origin", "USCHI")).thenReturn(originTarget);
    when(originTarget.queryParam("destination", "USDAL")).thenReturn(destinationTarget);
    when(destinationTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(request);
    doReturn(paths).when(request).get(any(GenericType.class));
    GraphTraversalClient traversalClient = new GraphTraversalClient();
    setField(traversalClient, "graphTraversalResource", root);

    List<TransitPath> result = traversalClient.findRoutes("USCHI", "USDAL");

    assertSame(paths, result);
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
