package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.junit.jupiter.api.Test;

class EventLineParserTest {

  @Test
  void parse_withValidLineCreatesRegistrationAttempt() {
    EventLineParser parser = new EventLineParser();

    var attempt = parser.parse("1/2/2026 3:4 AM,TRACK-1,V001,USCHI,LOAD");

    assertEquals("TRACK-1", attempt.getTrackingId().getIdString());
    assertEquals("V001", attempt.getVoyageNumber().getIdString());
    assertEquals("USCHI", attempt.getUnLocode().getIdString());
    assertEquals(HandlingEvent.Type.LOAD, attempt.getType());
  }

  @Test
  void parse_withBlankVoyage_keepsVoyageNull() {
    var attempt = new EventLineParser().parse("1/2/2026 3:4 AM,TRACK-1,,USCHI,RECEIVE");

    assertNull(attempt.getVoyageNumber());
  }

  @Test
  void parse_withInvalidLocationCodeWrapsConversionError() {
    EventLineParser parser = new EventLineParser();

    EventLineParseException exception =
        assertThrows(
            EventLineParseException.class,
            () -> parser.parse("1/2/2026 3:4 AM,TRACK-1,V001,BAD,LOAD"));

    assertEquals("Cannot parse UN location code", exception.getMessage());
  }
}
