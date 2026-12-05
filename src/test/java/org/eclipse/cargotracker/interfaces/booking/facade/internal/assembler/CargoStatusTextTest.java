package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.eclipse.cargotracker.domain.model.cargo.Delivery;
import org.eclipse.cargotracker.domain.model.cargo.TransportStatus;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class CargoStatusTextTest {

  @Test
  void forTransportStatus_returnsTextForEveryEnumValue() {
    CargoStatusText statusText = new CargoStatusText();
    Delivery delivery = mock(Delivery.class);
    Location location = mock(Location.class);
    Voyage voyage = mock(Voyage.class);
    VoyageNumber voyageNumber = mock(VoyageNumber.class);
    when(delivery.getLastKnownLocation()).thenReturn(location);
    when(location.getName()).thenReturn("Stockholm");
    when(delivery.getCurrentVoyage()).thenReturn(voyage);
    when(voyage.getVoyageNumber()).thenReturn(voyageNumber);
    when(voyageNumber.getIdString()).thenReturn("V100");

    for (TransportStatus status : TransportStatus.values()) {
      when(delivery.getTransportStatus()).thenReturn(status);

      String text = statusText.forTransportStatus(delivery);

      assertNotNull(text, status.name());
      assertTrue(!text.isBlank(), status.name());
    }
  }

  @Test
  void forHandlingEvent_returnsTextForEveryEnumValue() {
    CargoStatusText statusText = new CargoStatusText();

    for (HandlingEvent.Type type : HandlingEvent.Type.values()) {
      String text = statusText.forHandlingEvent(type, "Stockholm", "V100");

      assertNotNull(text, type.name());
      assertTrue(!text.isBlank(), type.name());
    }
  }

  @Test
  void forUnknownValues_returnsExistingFallbackText() {
    CargoStatusText statusText = new CargoStatusText();
    Delivery delivery = mock(Delivery.class);
    when(delivery.getTransportStatus()).thenReturn(null);

    assertTrue(statusText.forTransportStatus(delivery).contains("[Unknown"));
    assertTrue(statusText.forHandlingEvent(null, "Stockholm", "V100").contains("[Unknown"));
  }
}
