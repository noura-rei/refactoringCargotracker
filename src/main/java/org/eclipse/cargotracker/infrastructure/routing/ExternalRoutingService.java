package org.eclipse.cargotracker.infrastructure.routing;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.RouteSpecification;
import org.eclipse.cargotracker.domain.service.RoutingService;
import org.eclipse.pathfinder.api.TransitPath;

/** Adapts the external graph traversal service to the cargo routing domain. */
@Stateless
public class ExternalRoutingService implements RoutingService {

  @Inject private Logger logger;
  @Inject private GraphTraversalClient graphTraversalClient;
  @Inject private TransitPathTranslator transitPathTranslator;

  @Override
  public List<Itinerary> fetchRoutesForSpecification(RouteSpecification routeSpecification) {
    String origin = routeSpecification.getOrigin().getUnLocode().getIdString();
    String destination = routeSpecification.getDestination().getUnLocode().getIdString();
    List<TransitPath> transitPaths = graphTraversalClient.findRoutes(origin, destination);

    return transitPaths.stream()
        .map(transitPathTranslator::translate)
        .filter(
            itinerary -> {
              if (routeSpecification.isSatisfiedBy(itinerary)) {
                return true;
              }
              logger.log(
                  Level.FINE, "Received itinerary that did not satisfy the route specification");
              return false;
            })
        .collect(Collectors.toList());
  }
}
