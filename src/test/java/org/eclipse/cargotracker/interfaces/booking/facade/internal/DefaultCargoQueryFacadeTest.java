package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.CargoRepository;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEventRepository;
import org.eclipse.cargotracker.domain.model.handling.HandlingHistory;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoStatus;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.CargoRouteDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.CargoStatusDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.LocationDtoAssembler;
import org.junit.jupiter.api.Test;

class DefaultCargoQueryFacadeTest {

  @Test
  void loadCargoForRouting_withUnknownTrackingIdThrowsClearException() throws Exception {
    CargoRepository cargoRepository = mock(CargoRepository.class);
    when(cargoRepository.find(new TrackingId("MISSING"))).thenReturn(null);
    DefaultCargoQueryFacade facade = facade(cargoRepository, mock(HandlingEventRepository.class));

    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> facade.loadCargoForRouting("MISSING"));

    assertEquals("Unknown tracking ID: MISSING", exception.getMessage());
  }

  @Test
  void loadCargoForTracking_withUnknownTrackingIdReturnsNull() throws Exception {
    CargoRepository cargoRepository = mock(CargoRepository.class);
    when(cargoRepository.find(new TrackingId("MISSING"))).thenReturn(null);
    DefaultCargoQueryFacade facade = facade(cargoRepository, mock(HandlingEventRepository.class));

    assertNull(facade.loadCargoForTracking("MISSING"));
  }

  @Test
  void loadCargoForTracking_withCargoMapsHistoryAndReturnsStatus() throws Exception {
    CargoRepository cargoRepository = mock(CargoRepository.class);
    HandlingEventRepository handlingEventRepository = mock(HandlingEventRepository.class);
    CargoStatusDtoAssembler statusAssembler = mock(CargoStatusDtoAssembler.class);
    Cargo cargo = mock(Cargo.class);
    HandlingHistory history = mock(HandlingHistory.class);
    CargoStatus status = mock(CargoStatus.class);
    List<org.eclipse.cargotracker.domain.model.handling.HandlingEvent> events = List.of();
    TrackingId trackingId = new TrackingId("TRACK-1");
    when(cargoRepository.find(trackingId)).thenReturn(cargo);
    when(handlingEventRepository.lookupHandlingHistoryOfCargo(trackingId)).thenReturn(history);
    when(history.getDistinctEventsByCompletionTime()).thenReturn(events);
    when(statusAssembler.toDto(cargo, events)).thenReturn(status);
    DefaultCargoQueryFacade facade =
        facade(
            cargoRepository,
            handlingEventRepository,
            mock(CargoRouteDtoAssembler.class),
            statusAssembler,
            mock(LocationRepository.class),
            mock(LocationDtoAssembler.class));

    CargoStatus result = facade.loadCargoForTracking("TRACK-1");

    assertSame(status, result);
    verify(handlingEventRepository).lookupHandlingHistoryOfCargo(trackingId);
  }

  @Test
  void queryMethods_mapLocationsCargosAndTrackingIds() throws Exception {
    CargoRepository cargoRepository = mock(CargoRepository.class);
    LocationRepository locationRepository = mock(LocationRepository.class);
    LocationDtoAssembler locationAssembler = mock(LocationDtoAssembler.class);
    CargoRouteDtoAssembler routeAssembler = mock(CargoRouteDtoAssembler.class);
    Cargo cargo = mock(Cargo.class);
    CargoRoute route = mock(CargoRoute.class);
    org.eclipse.cargotracker.domain.model.location.Location domainLocation =
        mock(org.eclipse.cargotracker.domain.model.location.Location.class);
    org.eclipse.cargotracker.interfaces.booking.facade.dto.Location locationDto =
        mock(org.eclipse.cargotracker.interfaces.booking.facade.dto.Location.class);
    when(locationRepository.findAll()).thenReturn(List.of(domainLocation));
    when(locationAssembler.toDtoList(List.of(domainLocation))).thenReturn(List.of(locationDto));
    when(cargoRepository.findAll()).thenReturn(List.of(cargo));
    when(routeAssembler.toDto(cargo)).thenReturn(route);
    when(cargo.getTrackingId()).thenReturn(new TrackingId("TRACK-1"));
    DefaultCargoQueryFacade facade =
        facade(
            cargoRepository,
            mock(HandlingEventRepository.class),
            routeAssembler,
            mock(CargoStatusDtoAssembler.class),
            locationRepository,
            locationAssembler);

    assertEquals(List.of(locationDto), facade.listShippingLocations());
    assertEquals(List.of(route), facade.listAllCargos());
    assertEquals(List.of("TRACK-1"), facade.listAllTrackingIds());
  }

  private static DefaultCargoQueryFacade facade(
      CargoRepository cargoRepository, HandlingEventRepository handlingEventRepository)
      throws Exception {
    return facade(
        cargoRepository,
        handlingEventRepository,
        mock(CargoRouteDtoAssembler.class),
        mock(CargoStatusDtoAssembler.class),
        mock(LocationRepository.class),
        mock(LocationDtoAssembler.class));
  }

  private static DefaultCargoQueryFacade facade(
      CargoRepository cargoRepository,
      HandlingEventRepository handlingEventRepository,
      CargoRouteDtoAssembler routeAssembler,
      CargoStatusDtoAssembler statusAssembler,
      LocationRepository locationRepository,
      LocationDtoAssembler locationAssembler)
      throws Exception {
    DefaultCargoQueryFacade facade = new DefaultCargoQueryFacade();
    setField(facade, "cargoRepository", cargoRepository);
    setField(facade, "handlingEventRepository", handlingEventRepository);
    setField(facade, "cargoRouteDtoAssembler", routeAssembler);
    setField(facade, "cargoStatusDtoAssembler", statusAssembler);
    setField(facade, "locationRepository", locationRepository);
    setField(facade, "locationDtoAssembler", locationAssembler);
    return facade;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
