package org.eclipse.cargotracker.interfaces.handling.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class EventLineParseExceptionTest {

  @Test
  void constructor_withCause_exposesMessageCauseAndLine() {
    IllegalArgumentException cause = new IllegalArgumentException("bad value");

    EventLineParseException exception =
        new EventLineParseException("parse failed", cause, "invalid,line");

    assertEquals("parse failed", exception.getMessage());
    assertSame(cause, exception.getCause());
    assertEquals("invalid,line", exception.getLine());
  }

  @Test
  void constructor_withoutCause_exposesMessageAndLine() {
    EventLineParseException exception = new EventLineParseException("wrong fields", "too,few");

    assertEquals("wrong fields", exception.getMessage());
    assertNull(exception.getCause());
    assertEquals("too,few", exception.getLine());
  }

  @Test
  void constructor_withNullLine_preservesNullLine() {
    EventLineParseException exception = new EventLineParseException("parse failed", (String) null);

    assertNull(exception.getLine());
  }
}
