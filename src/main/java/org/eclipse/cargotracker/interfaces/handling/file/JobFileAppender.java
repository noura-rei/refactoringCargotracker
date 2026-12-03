package org.eclipse.cargotracker.interfaces.handling.file;

import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@ApplicationScoped
public class JobFileAppender {

  public void append(String directory, String fileName, String line) throws IOException {
    Path directoryPath = Path.of(directory);
    Files.createDirectories(directoryPath);
    Files.writeString(
        directoryPath.resolve(fileName),
        line + System.lineSeparator(),
        StandardOpenOption.CREATE,
        StandardOpenOption.APPEND);
  }
}
