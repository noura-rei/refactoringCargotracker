package org.eclipse.cargotracker.javafx.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InMemoryCargoServiceTest {

  private final InMemoryCargoService service = new InMemoryCargoService();
  private final LocalDate deadline = LocalDate.now().plusMonths(3);

  @Test
  void bookedCargoIsListedWithItsTrackingId() {
    String id = service.bookCargo("SESTO", "FIHEL", deadline);

    assertFalse(id.isBlank());
    assertEquals(1, service.listCargos().size());
    assertEquals(id, service.listCargos().get(0).trackingId());
  }

  @Test
  void originAndDestinationMustDiffer() {
    assertThrows(
        IllegalArgumentException.class, () -> service.bookCargo("SESTO", "SESTO", deadline));
  }

  @Test
  void allFieldsAreRequired() {
    assertThrows(IllegalArgumentException.class, () -> service.bookCargo(null, "FIHEL", deadline));
  }
}
