package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.eclipse.cargotracker.domain.model.voyage.VoyageRepository;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;

@ApplicationScoped
public class ItineraryFactory {

  @Inject private LocationRepository locationRepository;
  @Inject private VoyageRepository voyageRepository;

  public Itinerary fromDTO(RouteCandidate routeCandidate) {
    List<Leg> legs = new ArrayList<>(routeCandidate.getLegs().size());

    for (org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg legDTO :
        routeCandidate.getLegs()) {
      VoyageNumber voyageNumber = new VoyageNumber(legDTO.getVoyageNumber());
      Voyage voyage = voyageRepository.find(voyageNumber);
      Location from = locationRepository.find(new UnLocode(legDTO.getFromUnLocode()));
      Location to = locationRepository.find(new UnLocode(legDTO.getToUnLocode()));

      if (voyage == null) {
        throw new IllegalArgumentException("Unknown voyage number: " + voyageNumber);
      }
      if (from == null) {
        throw new IllegalArgumentException(
            "Unknown location UN/LOCODE: " + legDTO.getFromUnLocode());
      }
      if (to == null) {
        throw new IllegalArgumentException("Unknown location UN/LOCODE: " + legDTO.getToUnLocode());
      }

      legs.add(
          new Leg(
              voyage,
              from,
              to,
              DateConverter.toDateTime(legDTO.getLoadTime()),
              DateConverter.toDateTime(legDTO.getUnloadTime())));
    }
    return new Itinerary(legs);
  }
}
