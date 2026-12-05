package org.eclipse.cargotracker.interfaces.handling.file;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Field;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class FileProcessorJobListenerTest {

  @Test
  void beforeJob_logsStartingMessage() throws Exception {
    Logger logger = mock(Logger.class);
    FileProcessorJobListener listener = new FileProcessorJobListener();
    setField(listener, "logger", logger);

    listener.beforeJob();

    verify(logger)
        .log(
            org.mockito.ArgumentMatchers.eq(java.util.logging.Level.INFO),
            org.mockito.ArgumentMatchers.eq(
                "Handling event file processor batch job starting at {0}"),
            org.mockito.ArgumentMatchers.any(java.time.LocalDateTime.class));
  }

  @Test
  void afterJob_logsCompletedMessage() throws Exception {
    Logger logger = mock(Logger.class);
    FileProcessorJobListener listener = new FileProcessorJobListener();
    setField(listener, "logger", logger);

    listener.afterJob();

    verify(logger)
        .log(
            org.mockito.ArgumentMatchers.eq(java.util.logging.Level.INFO),
            org.mockito.ArgumentMatchers.eq(
                "Handling event file processor batch job completed at {0}"),
            org.mockito.ArgumentMatchers.any(java.time.LocalDateTime.class));
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
