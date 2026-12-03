package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.cargotracker.application.util.DateConverter;
import org.eclipse.cargotracker.domain.model.cargo.Leg;

@ApplicationScoped
public class LegDtoAssembler {

  @Inject private LocationDtoAssembler locationDtoAssembler;

  public org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg toDto(Leg leg) {
    return new org.eclipse.cargotracker.interfaces.booking.facade.dto.Leg(
        leg.getVoyage().getVoyageNumber().getIdString(),
        locationDtoAssembler.toDto(leg.getLoadLocation()),
        locationDtoAssembler.toDto(leg.getUnloadLocation()),
        DateConverter.toString(leg.getLoadTime()),
        DateConverter.toString(leg.getUnloadTime()));
  }
}
