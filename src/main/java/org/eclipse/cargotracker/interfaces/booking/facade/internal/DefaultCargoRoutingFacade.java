package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.cargotracker.application.BookingService;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoRoutingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.ItineraryCandidateDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.ItineraryFactory;

@ApplicationScoped
public class DefaultCargoRoutingFacade implements CargoRoutingFacade, Serializable {

  private static final long serialVersionUID = 1L;

  @Inject private BookingService bookingService;
  @Inject private ItineraryFactory itineraryFactory;
  @Inject private ItineraryCandidateDtoAssembler itineraryCandidateDtoAssembler;

  @Override
  public List<RouteCandidate> requestPossibleRoutesForCargo(String trackingId) {
    List<Itinerary> itineraries =
        bookingService.requestPossibleRoutesForCargo(new TrackingId(trackingId));
    return itineraries.stream()
        .map(itineraryCandidateDtoAssembler::toDto)
        .collect(Collectors.toList());
  }

  @Override
  public void assignCargoToRoute(String trackingId, RouteCandidate routeCandidate) {
    Itinerary itinerary = itineraryFactory.fromDTO(routeCandidate);
    bookingService.assignCargoToRoute(itinerary, new TrackingId(trackingId));
  }
}
