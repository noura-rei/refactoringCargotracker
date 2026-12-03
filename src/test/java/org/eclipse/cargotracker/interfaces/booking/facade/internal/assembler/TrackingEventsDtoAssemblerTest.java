package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class TrackingEventsDtoAssemblerTest {

  @Test
  void toDto_usesSharedHandlingEventDescriptionMapping() throws Exception {
    Cargo cargo = mock(Cargo.class);
    Itinerary itinerary = mock(Itinerary.class);
    HandlingEvent event = mock(HandlingEvent.class);
    Location location = mock(Location.class);
    Voyage voyage = mock(Voyage.class);
    VoyageNumber voyageNumber = mock(VoyageNumber.class);
    LocalDateTime completionTime = LocalDateTime.of(2026, 12, 3, 10, 30);
    when(cargo.getItinerary()).thenReturn(itinerary);
    when(itinerary.isExpected(event)).thenReturn(true);
    when(event.getLocation()).thenReturn(location);
    when(location.getName()).thenReturn("Chicago");
    when(event.getType()).thenReturn(HandlingEvent.Type.LOAD);
    when(event.getVoyage()).thenReturn(voyage);
    when(voyage.getVoyageNumber()).thenReturn(voyageNumber);
    when(voyageNumber.getIdString()).thenReturn("V100");
    when(event.getCompletionTime()).thenReturn(completionTime);
    TrackingEventsDtoAssembler assembler = new TrackingEventsDtoAssembler();
    setField(assembler, "cargoStatusText", new CargoStatusText());

    org.eclipse.cargotracker.interfaces.booking.facade.dto.TrackingEvents result =
        assembler.toDto(cargo, event);

    assertTrue(result.isExpected());
    assertEquals("Loaded onto voyage V100 in Chicago", result.getDescription());
    assertEquals(DateConverter.toString(completionTime), result.getTime());
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
