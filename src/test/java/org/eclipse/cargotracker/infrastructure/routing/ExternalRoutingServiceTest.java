package org.eclipse.cargotracker.infrastructure.routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.RouteSpecification;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.pathfinder.api.TransitPath;
import org.junit.jupiter.api.Test;

class ExternalRoutingServiceTest {

  @Test
  void fetchRoutesForSpecification_translatesAndFiltersRoutes() throws Exception {
    GraphTraversalClient client = mock(GraphTraversalClient.class);
    TransitPathTranslator translator = mock(TransitPathTranslator.class);
    Logger logger = mock(Logger.class);
    TransitPath matchingPath = new TransitPath();
    TransitPath rejectedPath = new TransitPath();
    List<TransitPath> paths = List.of(matchingPath, rejectedPath);
    Itinerary matchingItinerary = mock(Itinerary.class);
    Itinerary rejectedItinerary = mock(Itinerary.class);
    Location origin = mock(Location.class);
    Location destination = mock(Location.class);
    RouteSpecification specification = mock(RouteSpecification.class);
    when(origin.getUnLocode()).thenReturn(new UnLocode("USCHI"));
    when(destination.getUnLocode()).thenReturn(new UnLocode("USDAL"));
    when(specification.getOrigin()).thenReturn(origin);
    when(specification.getDestination()).thenReturn(destination);
    when(client.findRoutes("USCHI", "USDAL")).thenReturn(paths);
    when(translator.translate(matchingPath)).thenReturn(matchingItinerary);
    when(translator.translate(rejectedPath)).thenReturn(rejectedItinerary);
    when(specification.isSatisfiedBy(matchingItinerary)).thenReturn(true);
    when(specification.isSatisfiedBy(rejectedItinerary)).thenReturn(false);
    ExternalRoutingService service = service(client, translator, logger);

    List<Itinerary> result = service.fetchRoutesForSpecification(specification);

    assertEquals(List.of(matchingItinerary), result);
    verify(logger)
        .log(Level.FINE, "Received itinerary that did not satisfy the route specification");
  }

  @Test
  void fetchRoutesForSpecification_withNoExternalPaths_returnsEmptyList() throws Exception {
    GraphTraversalClient client = mock(GraphTraversalClient.class);
    Location origin = mock(Location.class);
    Location destination = mock(Location.class);
    RouteSpecification specification = mock(RouteSpecification.class);
    when(origin.getUnLocode()).thenReturn(new UnLocode("USCHI"));
    when(destination.getUnLocode()).thenReturn(new UnLocode("USDAL"));
    when(specification.getOrigin()).thenReturn(origin);
    when(specification.getDestination()).thenReturn(destination);
    when(client.findRoutes("USCHI", "USDAL")).thenReturn(List.of());
    ExternalRoutingService service =
        service(client, mock(TransitPathTranslator.class), mock(Logger.class));

    assertEquals(List.of(), service.fetchRoutesForSpecification(specification));
  }

  private static ExternalRoutingService service(
      GraphTraversalClient client, TransitPathTranslator translator, Logger logger)
      throws Exception {
    ExternalRoutingService service = new ExternalRoutingService();
    setField(service, "graphTraversalClient", client);
    setField(service, "transitPathTranslator", translator);
    setField(service, "logger", logger);
    return service;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
