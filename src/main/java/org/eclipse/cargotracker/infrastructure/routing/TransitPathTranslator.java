package org.eclipse.cargotracker.infrastructure.routing;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.eclipse.cargotracker.domain.model.voyage.VoyageRepository;
import org.eclipse.pathfinder.api.TransitEdge;
import org.eclipse.pathfinder.api.TransitPath;

@ApplicationScoped
public class TransitPathTranslator {

  @Inject private LocationRepository locationRepository;
  @Inject private VoyageRepository voyageRepository;

  public Itinerary translate(TransitPath transitPath) {
    List<Leg> legs =
        transitPath.getTransitEdges().stream().map(this::translateLeg).collect(Collectors.toList());
    return new Itinerary(legs);
  }

  private Leg translateLeg(TransitEdge edge) {
    VoyageNumber voyageNumber = new VoyageNumber(edge.getVoyageNumber());
    UnLocode fromCode = new UnLocode(edge.getFromUnLocode());
    UnLocode toCode = new UnLocode(edge.getToUnLocode());
    Voyage voyage = voyageRepository.find(voyageNumber);
    Location from = locationRepository.find(fromCode);
    Location to = locationRepository.find(toCode);

    if (voyage == null) {
      throw new IllegalArgumentException("Unknown voyage number: " + voyageNumber);
    }
    if (from == null) {
      throw new IllegalArgumentException("Unknown location UN/LOCODE: " + fromCode);
    }
    if (to == null) {
      throw new IllegalArgumentException("Unknown location UN/LOCODE: " + toCode);
    }

    return new Leg(voyage, from, to, edge.getFromDate(), edge.getToDate());
  }
}
