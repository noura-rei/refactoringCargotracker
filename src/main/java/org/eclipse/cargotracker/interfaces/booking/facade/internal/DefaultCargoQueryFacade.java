package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.CargoRepository;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.handling.HandlingEventRepository;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoStatus;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Location;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.CargoRouteDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.CargoStatusDtoAssembler;
import org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler.LocationDtoAssembler;

@ApplicationScoped
public class DefaultCargoQueryFacade implements CargoQueryFacade, Serializable {

  private static final long serialVersionUID = 1L;

  @Inject private LocationRepository locationRepository;
  @Inject private CargoRepository cargoRepository;
  @Inject private HandlingEventRepository handlingEventRepository;
  @Inject private CargoRouteDtoAssembler cargoRouteDtoAssembler;
  @Inject private CargoStatusDtoAssembler cargoStatusDtoAssembler;
  @Inject private LocationDtoAssembler locationDtoAssembler;

  @Override
  public List<Location> listShippingLocations() {
    return locationDtoAssembler.toDtoList(locationRepository.findAll());
  }

  @Override
  public CargoRoute loadCargoForRouting(String trackingIdValue) {
    Cargo cargo = cargoRepository.find(new TrackingId(trackingIdValue));
    if (cargo == null) {
      throw new IllegalArgumentException("Unknown tracking ID: " + trackingIdValue);
    }
    return cargoRouteDtoAssembler.toDto(cargo);
  }

  @Override
  public CargoStatus loadCargoForTracking(String trackingIdValue) {
    TrackingId trackingId = new TrackingId(trackingIdValue);
    Cargo cargo = cargoRepository.find(trackingId);
    if (cargo == null) {
      return null;
    }
    List<HandlingEvent> handlingEvents =
        handlingEventRepository
            .lookupHandlingHistoryOfCargo(trackingId)
            .getDistinctEventsByCompletionTime();
    return cargoStatusDtoAssembler.toDto(cargo, handlingEvents);
  }

  @Override
  public List<CargoRoute> listAllCargos() {
    return cargoRepository.findAll().stream()
        .map(cargoRouteDtoAssembler::toDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<String> listAllTrackingIds() {
    List<String> trackingIds = new ArrayList<>();
    cargoRepository
        .findAll()
        .forEach(cargo -> trackingIds.add(cargo.getTrackingId().getIdString()));
    return trackingIds;
  }
}
