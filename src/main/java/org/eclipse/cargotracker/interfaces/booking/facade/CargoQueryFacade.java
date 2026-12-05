package org.eclipse.cargotracker.interfaces.booking.facade;

import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoStatus;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Location;

public interface CargoQueryFacade {

  List<Location> listShippingLocations();

  CargoRoute loadCargoForRouting(String trackingId);

  CargoStatus loadCargoForTracking(String trackingId);

  List<CargoRoute> listAllCargos();

  List<String> listAllTrackingIds();
}
