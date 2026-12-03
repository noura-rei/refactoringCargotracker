package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.batch.runtime.context.JobContext;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LineParseExceptionListenerTest {

  @TempDir Path tempDirectory;

  @Test
  void onSkipReadItem_withParseException_appendsRejectedLineAndLogs() throws Exception {
    Path failedDirectory = tempDirectory.resolve("failed");
    Logger logger = mock(Logger.class);
    LineParseExceptionListener listener = listener(failedDirectory, logger);
    EventLineParseException parseException =
        new EventLineParseException("invalid line", "bad,event,line");

    listener.onSkipReadItem(parseException);

    Path outputFile;
    try (Stream<Path> files = Files.list(failedDirectory)) {
      outputFile = files.findFirst().orElseThrow();
    }
    assertEquals("bad,event,line" + System.lineSeparator(), Files.readString(outputFile));
    verify(logger).log(Level.WARNING, "Problem parsing event file line", parseException);
  }

  @Test
  void onSkipReadItem_withExistingArchive_appendsInsteadOfReplacing() throws Exception {
    Path failedDirectory = tempDirectory.resolve("failed");
    Files.createDirectories(failedDirectory);
    LineParseExceptionListener listener = listener(failedDirectory, mock(Logger.class));

    listener.onSkipReadItem(new EventLineParseException("first line", "first"));
    Path failedFile;
    try (Stream<Path> files = Files.list(failedDirectory)) {
      failedFile = files.findFirst().orElseThrow();
    }
    Files.writeString(failedFile, "existing line" + System.lineSeparator());
    listener.onSkipReadItem(new EventLineParseException("invalid line", "next line"));

    assertEquals(
        "existing line" + System.lineSeparator() + "next line" + System.lineSeparator(),
        Files.readString(failedFile));
  }

  @Test
  void onSkipReadItem_withOtherException_logsWarningAndDoesNotWrite() throws Exception {
    Path failedDirectory = tempDirectory.resolve("failed");
    Logger logger = mock(Logger.class);
    LineParseExceptionListener listener = listener(failedDirectory, logger);

    IllegalArgumentException exception = new IllegalArgumentException();
    listener.onSkipReadItem(exception);

    verify(logger).log(Level.WARNING, "Problem parsing event file line", exception);
    org.junit.jupiter.api.Assertions.assertFalse(Files.exists(failedDirectory));
  }

  private static LineParseExceptionListener listener(Path directory, Logger logger)
      throws Exception {
    JobContext context = mock(JobContext.class);
    Properties properties = new Properties();
    properties.setProperty("failed_directory", directory.toString());
    when(context.getProperties()).thenReturn(properties);
    when(context.getJobName()).thenReturn("job");
    when(context.getInstanceId()).thenReturn(1L);
    LineParseExceptionListener listener = new LineParseExceptionListener();
    setField(listener, "logger", logger);
    setField(listener, "jobContext", context);
    setField(listener, "fileAppender", new JobFileAppender());
    return listener;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
