package org.eclipse.cargotracker.interfaces.handling.file;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.util.DateConverter;

@ApplicationScoped
public class EventArchive {

  @Inject private JobFileAppender fileAppender;

  public void ensureDirectory(String directory) throws IOException {
    Files.createDirectories(Path.of(directory));
  }

  public void ensureFile(String directory, String fileName) throws IOException {
    Path file = Path.of(directory).resolve(fileName);
    Files.createDirectories(file.getParent());
    if (Files.notExists(file)) {
      Files.createFile(file);
    }
  }

  public void append(String directory, String fileName, HandlingEventRegistrationAttempt attempt)
      throws IOException {
    String line =
        DateConverter.toString(attempt.getRegistrationTime())
            + ","
            + DateConverter.toString(attempt.getCompletionTime())
            + ","
            + attempt.getTrackingId()
            + ","
            + attempt.getVoyageNumber()
            + ","
            + attempt.getUnLocode()
            + ","
            + attempt.getType();
    fileAppender.append(directory, fileName, line);
  }
}
