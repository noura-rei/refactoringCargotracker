package org.eclipse.cargotracker.interfaces.handling.file;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import jakarta.batch.operations.JobOperator;
import jakarta.batch.runtime.BatchRuntime;
import org.junit.jupiter.api.Test;

class UploadDirectoryScannerTest {

  @Test
  void processFiles_startsEventFileProcessorJob() {
    JobOperator jobOperator = mock(JobOperator.class);

    try (var batchRuntime = mockStatic(BatchRuntime.class)) {
      batchRuntime.when(BatchRuntime::getJobOperator).thenReturn(jobOperator);

      new UploadDirectoryScanner().processFiles();
      verify(jobOperator).start("EventFilesProcessorJob", null);
    }
  }
}
