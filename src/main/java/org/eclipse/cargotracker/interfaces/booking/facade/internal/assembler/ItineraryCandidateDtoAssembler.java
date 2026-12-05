package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;

@ApplicationScoped
public class ItineraryCandidateDtoAssembler {

  @Inject private LegDtoAssembler legDtoAssembler;

  public RouteCandidate toDto(Itinerary itinerary) {
    List<Leg> legDTOs =
        itinerary.getLegs().stream().map(legDtoAssembler::toDto).collect(Collectors.toList());
    return new RouteCandidate(legDTOs);
  }
}
