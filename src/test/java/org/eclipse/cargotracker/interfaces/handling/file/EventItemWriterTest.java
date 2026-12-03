package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.batch.runtime.context.JobContext;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.HandlingEventRegistrationEvents;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EventItemWriterTest {

  @TempDir Path tempDirectory;

  @Test
  void open_withMissingArchiveDirectory_createsDirectory() throws Exception {
    Path archiveDirectory = tempDirectory.resolve("archive");
    EventItemWriter writer = writer(archiveDirectory, mock(HandlingEventRegistrationEvents.class));

    writer.open(null);

    org.junit.jupiter.api.Assertions.assertTrue(Files.isDirectory(archiveDirectory));
  }

  @Test
  void open_withExistingArchiveDirectory_keepsDirectory() throws Exception {
    Path archiveDirectory = Files.createDirectory(tempDirectory.resolve("archive"));
    EventItemWriter writer = writer(archiveDirectory, mock(HandlingEventRegistrationEvents.class));

    writer.open(null);

    org.junit.jupiter.api.Assertions.assertTrue(Files.isDirectory(archiveDirectory));
  }

  @Test
  void writeItems_withAttempt_publishesAndArchivesFormattedEvent() throws Exception {
    Path archiveDirectory = Files.createDirectory(tempDirectory.resolve("archive"));
    HandlingEventRegistrationEvents registrationEvents =
        mock(HandlingEventRegistrationEvents.class);
    EventItemWriter writer = writer(archiveDirectory, registrationEvents);
    HandlingEventRegistrationAttempt attempt = attempt();

    writer.writeItems(List.of(attempt));

    verify(registrationEvents).receivedHandlingEventRegistrationAttempt(attempt);
    String expectedLine =
        DateConverter.toString(attempt.getRegistrationTime())
            + ","
            + DateConverter.toString(attempt.getCompletionTime())
            + ",TRACK-1,V001,USCHI,LOAD"
            + System.lineSeparator();
    assertEquals(
        expectedLine,
        Files.readString(archiveDirectory.resolve("archive_EventFilesProcessorJob_23.csv")));
  }

  @Test
  void writeItems_withEmptyList_createsEmptyArchive() throws Exception {
    Path archiveDirectory = Files.createDirectory(tempDirectory.resolve("archive"));
    EventItemWriter writer = writer(archiveDirectory, mock(HandlingEventRegistrationEvents.class));

    writer.writeItems(List.of());

    assertEquals(
        "", Files.readString(archiveDirectory.resolve("archive_EventFilesProcessorJob_23.csv")));
  }

  @Test
  void writeItems_withExistingArchive_appendsAnotherRecord() throws Exception {
    Path archiveDirectory = Files.createDirectory(tempDirectory.resolve("archive"));
    Path archiveFile = archiveDirectory.resolve("archive_EventFilesProcessorJob_23.csv");
    Files.writeString(archiveFile, "existing record" + System.lineSeparator());
    HandlingEventRegistrationAttempt attempt = attempt();
    EventItemWriter writer = writer(archiveDirectory, mock(HandlingEventRegistrationEvents.class));

    writer.writeItems(List.of(attempt));

    assertEquals(
        "existing record"
            + System.lineSeparator()
            + DateConverter.toString(attempt.getRegistrationTime())
            + ","
            + DateConverter.toString(attempt.getCompletionTime())
            + ",TRACK-1,V001,USCHI,LOAD"
            + System.lineSeparator(),
        Files.readString(archiveFile));
  }

  private static HandlingEventRegistrationAttempt attempt() {
    return new HandlingEventRegistrationAttempt(
        LocalDateTime.of(2026, 1, 2, 3, 4),
        LocalDateTime.of(2026, 1, 3, 5, 6),
        new TrackingId("TRACK-1"),
        new VoyageNumber("V001"),
        HandlingEvent.Type.LOAD,
        new UnLocode("USCHI"));
  }

  private static EventItemWriter writer(
      Path archiveDirectory, HandlingEventRegistrationEvents events) throws Exception {
    JobContext context = mock(JobContext.class);
    Properties properties = new Properties();
    properties.setProperty("archive_directory", archiveDirectory.toString());
    when(context.getProperties()).thenReturn(properties);
    when(context.getJobName()).thenReturn("EventFilesProcessorJob");
    when(context.getInstanceId()).thenReturn(23L);
    EventItemWriter writer = new EventItemWriter();
    setField(writer, "jobContext", context);
    setField(writer, "registrationEvents", events);
    EventArchive archive = new EventArchive();
    setField(archive, "fileAppender", new JobFileAppender());
    setField(writer, "eventArchive", archive);
    return writer;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
