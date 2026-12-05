package org.eclipse.cargotracker.application.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;

class DateConverterTest {

  @Test
  void toDate_withSingleDigitMonthAndDay_parsesDate() {
    assertEquals(LocalDate.of(2026, 1, 2), DateConverter.toDate("1/2/2026"));
  }

  @Test
  void toDate_withDoubleDigitMonthAndDay_parsesDate() {
    assertEquals(LocalDate.of(2026, 12, 31), DateConverter.toDate("12/31/2026"));
  }

  @Test
  void toDate_withInvalidValue_throwsDateTimeParseException() {
    assertThrows(DateTimeParseException.class, () -> DateConverter.toDate("2026-01-02"));
  }

  @Test
  void toDate_withNullValue_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> DateConverter.toDate(null));
  }

  @Test
  void toDateTime_withSingleDigitValuesAndMeridiem_parsesDateTime() {
    assertEquals(LocalDateTime.of(2026, 1, 2, 3, 4), DateConverter.toDateTime("1/2/2026 3:4 AM"));
  }

  @Test
  void toDateTime_withAfternoonTime_parsesDateTime() {
    assertEquals(
        LocalDateTime.of(2026, 12, 31, 23, 59), DateConverter.toDateTime("12/31/2026 11:59 PM"));
  }

  @Test
  void toDateTime_withInvalidValue_throwsDateTimeParseException() {
    assertThrows(
        DateTimeParseException.class, () -> DateConverter.toDateTime("not a date and time"));
  }

  @Test
  void toDateTime_withNullValue_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> DateConverter.toDateTime(null));
  }

  @Test
  void toString_withDate_formatsUsingConfiguredPattern() {
    assertEquals("1/2/2026", DateConverter.toString(LocalDate.of(2026, 1, 2)));
  }

  @Test
  void toString_withDateTime_formatsUsingConfiguredPattern() {
    assertEquals(
        "12/31/2026 11:59 PM", DateConverter.toString(LocalDateTime.of(2026, 12, 31, 23, 59)));
  }

  @Test
  void toString_withNullDate_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> DateConverter.toString((LocalDate) null));
  }

  @Test
  void toString_withNullDateTime_throwsNullPointerException() {
    assertThrows(NullPointerException.class, () -> DateConverter.toString((LocalDateTime) null));
  }

  @Test
  void privateConstructor_canBeInvokedReflectively() throws Exception {
    Constructor<DateConverter> constructor = DateConverter.class.getDeclaredConstructor();
    constructor.setAccessible(true);

    assertEquals(DateConverter.class, constructor.newInstance().getClass());
  }
}
