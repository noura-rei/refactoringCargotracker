package org.eclipse.cargotracker.interfaces.handling.file;

import jakarta.batch.api.chunk.listener.SkipReadListener;
import jakarta.batch.runtime.context.JobContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.logging.Level;
import java.util.logging.Logger;

@Dependent
@Named("LineParseExceptionListener")
public class LineParseExceptionListener implements SkipReadListener {

  private static final String FAILED_DIRECTORY = "failed_directory";

  @Inject private Logger logger;

  @Inject private JobContext jobContext;
  @Inject private JobFileAppender fileAppender;

  @Override
  public void onSkipReadItem(Exception e) throws Exception {
    if (!(e instanceof EventLineParseException)) {
      logger.log(Level.WARNING, "Problem parsing event file line", e);
      return;
    }
    EventLineParseException parseException = (EventLineParseException) e;
    logger.log(Level.WARNING, "Problem parsing event file line", parseException);
    String fileName =
        "failed_" + jobContext.getJobName() + "_" + jobContext.getInstanceId() + ".csv";
    fileAppender.append(
        jobContext.getProperties().getProperty(FAILED_DIRECTORY),
        fileName,
        parseException.getLine());
  }
}
