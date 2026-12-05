package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.application.BookingService;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.ItineraryCandidateDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.ItineraryFactory;
import org.junit.jupiter.api.Test;

class DefaultCargoRoutingFacadeTest {

  @Test
  void requestPossibleRoutesForCargo_mapsDomainItineraries() throws Exception {
    BookingService bookingService = mock(BookingService.class);
    ItineraryCandidateDtoAssembler assembler = mock(ItineraryCandidateDtoAssembler.class);
    Itinerary itinerary = mock(Itinerary.class);
    RouteCandidate candidate = mock(RouteCandidate.class);
    when(bookingService.requestPossibleRoutesForCargo(new TrackingId("TRACK-1")))
        .thenReturn(List.of(itinerary));
    when(assembler.toDto(itinerary)).thenReturn(candidate);
    DefaultCargoRoutingFacade facade = new DefaultCargoRoutingFacade();
    setField(facade, "bookingService", bookingService);
    setField(facade, "itineraryCandidateDtoAssembler", assembler);

    List<RouteCandidate> result = facade.requestPossibleRoutesForCargo("TRACK-1");

    assertSame(candidate, result.get(0));
    verify(assembler).toDto(itinerary);
  }

  @Test
  void assignCargoToRoute_usesFactoryAndBookingService() throws Exception {
    BookingService bookingService = mock(BookingService.class);
    ItineraryFactory factory = mock(ItineraryFactory.class);
    RouteCandidate candidate = mock(RouteCandidate.class);
    Itinerary itinerary = mock(Itinerary.class);
    when(factory.fromDTO(candidate)).thenReturn(itinerary);
    DefaultCargoRoutingFacade facade = new DefaultCargoRoutingFacade();
    setField(facade, "bookingService", bookingService);
    setField(facade, "itineraryFactory", factory);

    facade.assignCargoToRoute("TRACK-1", candidate);

    verify(bookingService).assignCargoToRoute(itinerary, new TrackingId("TRACK-1"));
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
