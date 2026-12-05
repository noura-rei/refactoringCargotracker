package org.eclipse.cargotracker.interfaces.handling.file;

import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.function.Supplier;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;

@ApplicationScoped
public class EventLineParser {

  public HandlingEventRegistrationAttempt parse(String line) throws EventLineParseException {
    String[] fields = line.split(",");
    if (fields.length != 5) {
      throw new EventLineParseException("Wrong number of data elements", line);
    }

    LocalDateTime completionTime =
        parseValue(line, "Cannot parse completion time", () -> DateConverter.toDateTime(fields[0]));
    TrackingId trackingId =
        parseValue(line, "Cannot parse tracking ID", () -> new TrackingId(fields[1]));
    VoyageNumber voyageNumber =
        fields[2].isBlank()
            ? null
            : parseValue(line, "Cannot parse voyage number", () -> new VoyageNumber(fields[2]));
    UnLocode unLocode =
        parseValue(line, "Cannot parse UN location code", () -> new UnLocode(fields[3]));
    HandlingEvent.Type eventType =
        parseValue(line, "Cannot parse event type", () -> HandlingEvent.Type.valueOf(fields[4]));

    return new HandlingEventRegistrationAttempt(
        LocalDateTime.now(), completionTime, trackingId, voyageNumber, eventType, unLocode);
  }

  private static <T> T parseValue(String line, String message, Supplier<T> parser) {
    try {
      return parser.get();
    } catch (IllegalArgumentException | DateTimeParseException e) {
      throw new EventLineParseException(message, e, line);
    }
  }
}
