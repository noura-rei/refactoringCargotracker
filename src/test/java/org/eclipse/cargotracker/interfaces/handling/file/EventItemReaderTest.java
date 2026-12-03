package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.batch.runtime.context.JobContext;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EventItemReaderTest {

  @TempDir Path tempDirectory;
  private EventItemReader activeReader;

  @AfterEach
  void closeOpenReaderFile() throws Exception {
    if (activeReader != null) {
      Field field = EventItemReader.class.getDeclaredField("currentFile");
      field.setAccessible(true);
      java.io.RandomAccessFile file = (java.io.RandomAccessFile) field.get(activeReader);
      if (file != null) {
        file.close();
      }
    }
  }

  @Test
  void open_withMissingUploadDirectory_createsDirectoryAndHasNoItems() throws Exception {
    Path uploadDirectory = tempDirectory.resolve("not-yet-created");
    EventItemReader reader = reader(uploadDirectory);

    reader.open(null);

    assertTrue(Files.isDirectory(uploadDirectory));
    assertNull(reader.readItem());
    assertTrue(reader.checkpointInfo() instanceof EventFilesCheckpoint);
  }

  @Test
  void open_withEmptyUploadDirectory_hasNoItems() throws Exception {
    Path uploadDirectory = Files.createDirectory(tempDirectory.resolve("empty"));
    EventItemReader reader = reader(uploadDirectory);

    reader.open(null);

    assertNull(reader.readItem());
    assertNull(((EventFilesCheckpoint) reader.checkpointInfo()).currentFile());
  }

  @Test
  void readItem_withValidLineParsesEventAndDeletesFinishedFile() throws Exception {
    Path uploadDirectory = Files.createDirectory(tempDirectory.resolve("upload"));
    Path file = uploadDirectory.resolve("events.csv");
    Files.writeString(file, "1/2/2026 3:4 AM,TRACK-1,V001,USCHI,LOAD" + System.lineSeparator());
    EventItemReader reader = reader(uploadDirectory);
    reader.open(null);

    Object result = reader.readItem();
    EventFilesCheckpoint checkpoint = (EventFilesCheckpoint) reader.checkpointInfo();

    assertTrue(result instanceof HandlingEventRegistrationAttempt);
    HandlingEventRegistrationAttempt attempt = (HandlingEventRegistrationAttempt) result;
    assertEquals("TRACK-1", attempt.getTrackingId().getIdString());
    assertEquals("V001", attempt.getVoyageNumber().getIdString());
    assertEquals("USCHI", attempt.getUnLocode().getIdString());
    assertEquals(HandlingEvent.Type.LOAD, attempt.getType());
    assertEquals(2026, attempt.getCompletionTime().getYear());
    assertTrue(checkpoint.getFilePointer() > 0);
    assertNull(reader.readItem());
    assertFalse(Files.exists(file));
    assertNull(checkpoint.currentFile());
  }

  @Test
  void readItem_withBlankVoyageAndNonVoyageEvent_returnsNullVoyage() throws Exception {
    Path uploadDirectory = Files.createDirectory(tempDirectory.resolve("upload"));
    Files.writeString(
        uploadDirectory.resolve("events.csv"),
        "1/2/2026 3:4 AM,TRACK-1,,USCHI,RECEIVE" + System.lineSeparator());
    EventItemReader reader = reader(uploadDirectory);
    reader.open(null);

    HandlingEventRegistrationAttempt attempt = (HandlingEventRegistrationAttempt) reader.readItem();

    assertNull(attempt.getVoyageNumber());
    assertEquals(HandlingEvent.Type.RECEIVE, attempt.getType());
  }

  @Test
  void readItem_withMultipleCheckpointFiles_advancesAndReadsNextFile() throws Exception {
    Path first = tempDirectory.resolve("first.csv");
    Path second = tempDirectory.resolve("second.csv");
    Files.writeString(first, "1/2/2026 3:4 AM,TRACK-1,,USCHI,RECEIVE" + System.lineSeparator());
    Files.writeString(second, "1/3/2026 3:4 AM,TRACK-2,,USCHI,CLAIM" + System.lineSeparator());
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    checkpoint.setFiles(List.of(first.toFile(), second.toFile()));
    EventItemReader reader = reader(tempDirectory);
    reader.open(checkpoint);

    HandlingEventRegistrationAttempt firstAttempt =
        (HandlingEventRegistrationAttempt) reader.readItem();
    HandlingEventRegistrationAttempt secondAttempt =
        (HandlingEventRegistrationAttempt) reader.readItem();
    Object endOfInput = reader.readItem();

    assertEquals("TRACK-1", firstAttempt.getTrackingId().getIdString());
    assertEquals("TRACK-2", secondAttempt.getTrackingId().getIdString());
    assertEquals(HandlingEvent.Type.CLAIM, secondAttempt.getType());
    assertNull(endOfInput);
    assertFalse(Files.exists(first));
    assertFalse(Files.exists(second));
    assertEquals(0, checkpoint.getFilePointer());
  }

  @Test
  void open_withCheckpoint_resumesAtSavedFilePointer() throws Exception {
    Path file = tempDirectory.resolve("events.csv");
    String firstLine = "1/2/2026 3:4 AM,TRACK-1,,USCHI,RECEIVE" + System.lineSeparator();
    String secondLine = "1/3/2026 3:4 AM,TRACK-2,,USCHI,CLAIM" + System.lineSeparator();
    Files.writeString(file, firstLine + secondLine);
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    checkpoint.setFiles(List.of(file.toFile()));
    checkpoint.setFilePointer(firstLine.length());
    EventItemReader reader = reader(tempDirectory);

    reader.open(checkpoint);
    HandlingEventRegistrationAttempt attempt = (HandlingEventRegistrationAttempt) reader.readItem();

    assertEquals("TRACK-2", attempt.getTrackingId().getIdString());
    assertEquals(HandlingEvent.Type.CLAIM, attempt.getType());
  }

  @Test
  void readItem_withWrongColumnCount_throwsParseExceptionWithOriginalLine() throws Exception {
    assertParseFailure("bad,line", "Wrong number of data elements");
  }

  @Test
  void readItem_withInvalidCompletionTime_throwsParseExceptionWithCause() throws Exception {
    assertParseFailure("not-a-date,TRACK-1,,USCHI,RECEIVE", "Cannot parse completion time");
  }

  @Test
  void readItem_withInvalidUnLocode_throwsParseExceptionWithCause() throws Exception {
    assertParseFailure("1/2/2026 3:4 AM,TRACK-1,,BAD,RECEIVE", "Cannot parse UN location code");
  }

  @Test
  void readItem_withInvalidEventType_throwsParseExceptionWithCause() throws Exception {
    assertParseFailure("1/2/2026 3:4 AM,TRACK-1,,USCHI,NOT_AN_EVENT", "Cannot parse event type");
  }

  @Test
  void checkpointInfo_afterOpen_returnsSameCheckpoint() throws Exception {
    EventItemReader reader = reader(Files.createDirectory(tempDirectory.resolve("empty")));
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    checkpoint.setFiles(List.of());

    reader.open(checkpoint);

    assertTrue(reader.checkpointInfo() == checkpoint);
  }

  @Test
  void closeCurrentFile_whenNoFileIsOpen_doesNothing() throws Exception {
    EventItemReader reader = reader(tempDirectory);
    Method closeCurrentFile = EventItemReader.class.getDeclaredMethod("closeCurrentFile");
    closeCurrentFile.setAccessible(true);

    assertDoesNotThrow(() -> closeCurrentFile.invoke(reader));
  }

  private void assertParseFailure(String line, String expectedMessage) throws Exception {
    Path uploadDirectory =
        Files.createDirectory(tempDirectory.resolve("upload-" + System.nanoTime()));
    Files.writeString(uploadDirectory.resolve("bad.csv"), line + System.lineSeparator());
    EventItemReader reader = reader(uploadDirectory);
    reader.open(null);

    EventLineParseException exception =
        assertThrows(EventLineParseException.class, reader::readItem);

    assertEquals(expectedMessage, exception.getMessage());
    assertEquals(line, exception.getLine());
  }

  private EventItemReader reader(Path uploadDirectory) throws Exception {
    JobContext context = mock(JobContext.class);
    Properties properties = new Properties();
    properties.setProperty("upload_directory", uploadDirectory.toString());
    when(context.getProperties()).thenReturn(properties);
    EventItemReader reader = new EventItemReader();
    setField(reader, "jobContext", context);
    setField(reader, "logger", mock(Logger.class));
    setField(reader, "eventLineParser", new EventLineParser());
    activeReader = reader;
    return reader;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
