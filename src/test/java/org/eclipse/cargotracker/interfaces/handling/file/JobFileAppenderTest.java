package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JobFileAppenderTest {

  @TempDir Path tempDirectory;

  @Test
  void append_createsDirectoryAndAppendsLines() throws Exception {
    Path directory = tempDirectory.resolve("created").resolve("failed");
    JobFileAppender appender = new JobFileAppender();

    appender.append(directory.toString(), "failed.csv", "first");
    appender.append(directory.toString(), "failed.csv", "second");

    assertEquals(
        "first" + System.lineSeparator() + "second" + System.lineSeparator(),
        Files.readString(directory.resolve("failed.csv")));
  }
}
