package org.eclipse.cargotracker.interfaces.handling.file;

import jakarta.batch.api.chunk.AbstractItemWriter;
import jakarta.batch.runtime.context.JobContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;
import java.io.Serializable;
import java.util.List;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.HandlingEventRegistrationEvents;

@Dependent
@Named("EventItemWriter")
public class EventItemWriter extends AbstractItemWriter {

  private static final String ARCHIVE_DIRECTORY = "archive_directory";

  @Inject private JobContext jobContext;
  @Inject private HandlingEventRegistrationEvents registrationEvents;
  @Inject private EventArchive eventArchive;

  @Override
  public void open(Serializable checkpoint) throws Exception {
    eventArchive.ensureDirectory(jobContext.getProperties().getProperty(ARCHIVE_DIRECTORY));
  }

  @Override
  @Transactional
  public void writeItems(List<Object> items) throws Exception {
    String archiveDirectory = jobContext.getProperties().getProperty(ARCHIVE_DIRECTORY);
    String archiveFileName =
        "archive_" + jobContext.getJobName() + "_" + jobContext.getInstanceId() + ".csv";
    eventArchive.ensureFile(archiveDirectory, archiveFileName);
    for (Object item : items) {
      HandlingEventRegistrationAttempt attempt = (HandlingEventRegistrationAttempt) item;
      registrationEvents.receivedHandlingEventRegistrationAttempt(attempt);
      eventArchive.append(archiveDirectory, archiveFileName, attempt);
    }
  }
}
