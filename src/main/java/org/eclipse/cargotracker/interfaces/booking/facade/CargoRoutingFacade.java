package org.eclipse.cargotracker.interfaces.booking.facade;

import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;

public interface CargoRoutingFacade {

  List<RouteCandidate> requestPossibleRoutesForCargo(String trackingId);

  void assignCargoToRoute(String trackingId, RouteCandidate route);
}
