package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EventArchiveTest {

  @TempDir Path tempDirectory;

  @Test
  void append_writesTheExistingSixColumnArchiveFormat() throws Exception {
    EventArchive archive = new EventArchive();
    java.lang.reflect.Field field = EventArchive.class.getDeclaredField("fileAppender");
    field.setAccessible(true);
    field.set(archive, new JobFileAppender());
    HandlingEventRegistrationAttempt attempt =
        new HandlingEventRegistrationAttempt(
            LocalDateTime.of(2026, 1, 2, 3, 4),
            LocalDateTime.of(2026, 1, 3, 5, 6),
            new TrackingId("TRACK-1"),
            new VoyageNumber("V001"),
            HandlingEvent.Type.LOAD,
            new UnLocode("USCHI"));

    archive.append(tempDirectory.toString(), "archive.csv", attempt);

    String expected =
        DateConverter.toString(attempt.getRegistrationTime())
            + ","
            + DateConverter.toString(attempt.getCompletionTime())
            + ",TRACK-1,V001,USCHI,LOAD"
            + System.lineSeparator();
    assertEquals(expected, Files.readString(tempDirectory.resolve("archive.csv")));
  }
}
