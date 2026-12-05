package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.File;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventFilesCheckpointTest {

  @Test
  void currentFile_beforeFilesAreSet_returnsNull() {
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();

    assertNull(checkpoint.currentFile());
  }

  @Test
  void currentFile_withFiles_returnsFirstFile() {
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    File first = new File("first.csv");
    File second = new File("second.csv");
    checkpoint.setFiles(List.of(first, second));

    assertSame(first, checkpoint.currentFile());
  }

  @Test
  void nextFile_withRemainingFile_resetsPointerAndAdvances() {
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    File first = new File("first.csv");
    File second = new File("second.csv");
    checkpoint.setFiles(List.of(first, second));
    checkpoint.setFilePointer(42);

    File next = checkpoint.nextFile();

    assertSame(second, next);
    assertEquals(0, checkpoint.getFilePointer());
    assertSame(second, checkpoint.currentFile());
  }

  @Test
  void nextFile_whenAtLastFile_returnsNullAndKeepsIndexPastEnd() {
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();
    checkpoint.setFiles(List.of(new File("only.csv")));
    checkpoint.setFilePointer(12);

    File next = checkpoint.nextFile();

    assertNull(next);
    assertEquals(0, checkpoint.getFilePointer());
    assertNull(checkpoint.currentFile());
    assertNull(checkpoint.nextFile());
  }

  @Test
  void setFilePointer_withAnyLongValue_storesValue() {
    EventFilesCheckpoint checkpoint = new EventFilesCheckpoint();

    checkpoint.setFilePointer(Long.MAX_VALUE);

    assertEquals(Long.MAX_VALUE, checkpoint.getFilePointer());
  }
}
