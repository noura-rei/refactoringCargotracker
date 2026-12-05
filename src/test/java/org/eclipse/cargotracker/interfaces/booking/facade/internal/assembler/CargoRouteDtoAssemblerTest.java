package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.Delivery;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.RouteSpecification;
import org.eclipse.cargotracker.domain.model.cargo.RoutingStatus;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.cargo.TransportStatus;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.junit.jupiter.api.Test;

class CargoRouteDtoAssemblerTest {

  @Test
  void toDto_formatsDeadlineOutsideDtoConstructor() throws Exception {
    Cargo cargo = mock(Cargo.class);
    Itinerary itinerary = mock(Itinerary.class);
    RouteSpecification specification = mock(RouteSpecification.class);
    Delivery delivery = mock(Delivery.class);
    Location origin = mock(Location.class);
    Location destination = mock(Location.class);
    TrackingId trackingId = new TrackingId("TRACK-1");
    LocalDate deadline = LocalDate.of(2026, 12, 3);
    when(cargo.getTrackingId()).thenReturn(trackingId);
    when(cargo.getItinerary()).thenReturn(itinerary);
    when(itinerary.getLegs()).thenReturn(List.of());
    when(cargo.getOrigin()).thenReturn(origin);
    when(cargo.getRouteSpecification()).thenReturn(specification);
    when(specification.getDestination()).thenReturn(destination);
    when(specification.getArrivalDeadline()).thenReturn(deadline);
    when(cargo.getDelivery()).thenReturn(delivery);
    when(delivery.getRoutingStatus()).thenReturn(RoutingStatus.NOT_ROUTED);
    when(delivery.getTransportStatus()).thenReturn(TransportStatus.NOT_RECEIVED);
    LocationDtoAssembler locationAssembler = mock(LocationDtoAssembler.class);
    when(locationAssembler.toDto(origin))
        .thenReturn(
            new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                "USCHI", "Chicago"));
    when(locationAssembler.toDto(destination))
        .thenReturn(
            new org.eclipse.cargotracker.interfaces.booking.facade.dto.Location(
                "SESTO", "Stockholm"));
    CargoRouteDtoAssembler assembler = new CargoRouteDtoAssembler();
    setField(assembler, "locationDtoAssembler", locationAssembler);
    setField(assembler, "legDtoAssembler", mock(LegDtoAssembler.class));

    org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute result =
        assembler.toDto(cargo);

    assertEquals(DateConverter.toString(deadline), result.getArrivalDeadline());
    assertEquals("TRACK-1", result.getTrackingId());
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
