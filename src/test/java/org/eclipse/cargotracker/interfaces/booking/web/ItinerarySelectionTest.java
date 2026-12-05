package org.eclipse.cargotracker.interfaces.booking.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoRoutingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;
import org.junit.jupiter.api.Test;

class ItinerarySelectionTest {

  @Test
  void load_withTrackingIdLoadsCargoAndCandidates() throws Exception {
    CargoQueryFacade queryFacade = mock(CargoQueryFacade.class);
    CargoRoutingFacade routingFacade = mock(CargoRoutingFacade.class);
    CargoRoute cargo = mock(CargoRoute.class);
    List<RouteCandidate> candidates =
        List.of(mock(RouteCandidate.class), mock(RouteCandidate.class));
    when(queryFacade.loadCargoForRouting("TRACK-1")).thenReturn(cargo);
    when(routingFacade.requestPossibleRoutesForCargo("TRACK-1")).thenReturn(candidates);
    ItinerarySelection selection = new ItinerarySelection();
    setField(selection, "cargoQueryFacade", queryFacade);
    setField(selection, "cargoRoutingFacade", routingFacade);

    selection.setTrackingId("TRACK-1");
    selection.load();

    assertSame(cargo, selection.getCargo());
    assertSame(candidates, selection.getRouteCandidates());
    assertEquals("TRACK-1", selection.getTrackingId());
    verify(queryFacade).loadCargoForRouting("TRACK-1");
    verify(routingFacade).requestPossibleRoutesForCargo("TRACK-1");
  }

  @Test
  void assignItinerary_withValidIndexAssignsCandidateAndReturnsRedirect() throws Exception {
    CargoRoutingFacade facade = mock(CargoRoutingFacade.class);
    RouteCandidate first = mock(RouteCandidate.class);
    RouteCandidate selected = mock(RouteCandidate.class);
    ItinerarySelection selection = new ItinerarySelection();
    setField(selection, "cargoRoutingFacade", facade);
    selection.setTrackingId("TRACK 1");
    setField(selection, "routeCandidates", List.of(first, selected));

    String result = selection.assignItinerary(1);

    assertEquals("show.html?faces-redirect=true&trackingId=TRACK 1", result);
    verify(facade).assignCargoToRoute("TRACK 1", selected);
  }

  @Test
  void assignItinerary_withIndexAtListSizeThrowsIndexOutOfBounds() throws Exception {
    ItinerarySelection selection = new ItinerarySelection();
    setField(selection, "routeCandidates", List.of(mock(RouteCandidate.class)));

    assertThrows(IndexOutOfBoundsException.class, () -> selection.assignItinerary(1));
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
