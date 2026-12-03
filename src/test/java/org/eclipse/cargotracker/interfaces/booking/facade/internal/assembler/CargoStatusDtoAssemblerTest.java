package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.Delivery;
import org.eclipse.cargotracker.domain.model.cargo.RouteSpecification;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.cargo.TransportStatus;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class CargoStatusDtoAssemblerTest {

  @Test
  void toDto_usesSharedTransportStatusTextMapping() throws Exception {
    Cargo cargo = mock(Cargo.class);
    Delivery delivery = mock(Delivery.class);
    RouteSpecification specification = mock(RouteSpecification.class);
    Location destination = mock(Location.class);
    Location lastKnownLocation = mock(Location.class);
    Voyage currentVoyage = mock(Voyage.class);
    VoyageNumber voyageNumber = mock(VoyageNumber.class);
    when(cargo.getTrackingId()).thenReturn(new TrackingId("TRACK-1"));
    when(cargo.getRouteSpecification()).thenReturn(specification);
    when(specification.getDestination()).thenReturn(destination);
    when(destination.getName()).thenReturn("Stockholm");
    when(cargo.getDelivery()).thenReturn(delivery);
    when(delivery.getTransportStatus()).thenReturn(TransportStatus.ONBOARD_CARRIER);
    when(delivery.getCurrentVoyage()).thenReturn(currentVoyage);
    when(currentVoyage.getVoyageNumber()).thenReturn(voyageNumber);
    when(voyageNumber.getIdString()).thenReturn("V100");
    when(delivery.isMisdirected()).thenReturn(false);
    when(delivery.getEstimatedTimeOfArrival()).thenReturn(null);
    when(delivery.getNextExpectedActivity()).thenReturn(null);
    TrackingEventsDtoAssembler trackingEventsAssembler = mock(TrackingEventsDtoAssembler.class);
    CargoStatusDtoAssembler assembler = new CargoStatusDtoAssembler();
    setField(assembler, "assembler", trackingEventsAssembler);
    setField(assembler, "cargoStatusText", new CargoStatusText());

    org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoStatus result =
        assembler.toDto(cargo, List.of());

    assertEquals("Onboard voyage V100", result.getStatusText());
    assertEquals("Stockholm", result.getDestination());
    assertEquals("?", result.getEta());
    assertEquals("", result.getNextExpectedActivity());
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
