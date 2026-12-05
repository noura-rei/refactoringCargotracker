package org.eclipse.cargotracker.application.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HAMBURG;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HELSINKI;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.STOCKHOLM;
import static org.eclipse.cargotracker.domain.model.voyage.SampleVoyages.CM001;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import org.eclipse.cargotracker.application.CargoNotFoundException;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.CargoRepository;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.cargo.RoutingStatus;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.LocationRepository;
import org.eclipse.cargotracker.domain.model.location.SampleLocations;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.service.RoutingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test of the application service with hand-written fakes: no container, no database, so
 * JaCoCo can measure the coverage of the application package.
 */
class DefaultBookingServiceTest {

  private static final LocalDate DEADLINE = LocalDate.now().plusMonths(3);

  private FakeCargoRepository cargos;
  private final List<Itinerary> routesToReturn = new ArrayList<>();
  private DefaultBookingService service;

  @BeforeEach
  void setUp() {
    cargos = new FakeCargoRepository();
    RoutingService routing = specification -> routesToReturn; // single-method interface
    service =
        new DefaultBookingService(
            cargos, new FakeLocationRepository(), routing, Logger.getLogger("test"));
  }

  private TrackingId bookStockholmToHelsinki() {
    return service.bookNewCargo(STOCKHOLM.getUnLocode(), HELSINKI.getUnLocode(), DEADLINE);
  }

  @Test
  void bookNewCargoStoresACargoWithTheRequestedRoute() {
    TrackingId id = bookStockholmToHelsinki();

    Cargo cargo = cargos.find(id);
    assertThat(cargo).isNotNull();
    assertThat(cargo.getOrigin()).isEqualTo(STOCKHOLM);
    assertThat(cargo.getRouteSpecification().getDestination()).isEqualTo(HELSINKI);
    assertThat(cargo.getRouteSpecification().getArrivalDeadline()).isEqualTo(DEADLINE);
  }

  @Test
  void changeDestinationUpdatesTheStoredCargo() {
    TrackingId id = bookStockholmToHelsinki();

    service.changeDestination(id, HAMBURG.getUnLocode());

    assertThat(cargos.find(id).getRouteSpecification().getDestination()).isEqualTo(HAMBURG);
    assertThat(cargos.find(id).getOrigin()).isEqualTo(STOCKHOLM);
  }

  @Test
  void changeDeadlineUpdatesTheStoredCargo() {
    TrackingId id = bookStockholmToHelsinki();
    LocalDate later = DEADLINE.plusMonths(1);

    service.changeDeadline(id, later);

    assertThat(cargos.find(id).getRouteSpecification().getArrivalDeadline()).isEqualTo(later);
  }

  @Test
  void assigningAMatchingItineraryRoutesTheCargo() {
    TrackingId id = bookStockholmToHelsinki();
    LocalDateTime now = LocalDateTime.now();
    Itinerary itinerary =
        new Itinerary(
            List.of(new Leg(CM001, STOCKHOLM, HELSINKI, now.plusDays(1), now.plusDays(2))));

    service.assignCargoToRoute(itinerary, id);

    assertThat(cargos.find(id).getItinerary()).isEqualTo(itinerary);
    assertThat(cargos.find(id).getDelivery().getRoutingStatus()).isEqualTo(RoutingStatus.ROUTED);
  }

  @Test
  void operationsOnAnUnknownCargoFailWithACleanException() {
    TrackingId unknown = new TrackingId("UNKNOWN");

    assertThrows(
        CargoNotFoundException.class,
        () -> service.changeDestination(unknown, HAMBURG.getUnLocode()));
    assertThrows(CargoNotFoundException.class, () -> service.changeDeadline(unknown, DEADLINE));
    assertThrows(
        CargoNotFoundException.class,
        () -> service.assignCargoToRoute(Itinerary.EMPTY_ITINERARY, unknown));
  }

  @Test
  void possibleRoutesAreEmptyForAnUnknownCargo() {
    assertThat(service.requestPossibleRoutesForCargo(new TrackingId("UNKNOWN"))).isEmpty();
  }

  @Test
  void possibleRoutesComeFromTheRoutingService() {
    TrackingId id = bookStockholmToHelsinki();
    routesToReturn.add(Itinerary.EMPTY_ITINERARY);

    assertThat(service.requestPossibleRoutesForCargo(id))
        .containsExactly(Itinerary.EMPTY_ITINERARY);
  }

  // ---------- fakes ----------

  private static class FakeCargoRepository implements CargoRepository {
    private final Map<TrackingId, Cargo> store = new HashMap<>();
    private int counter;

    @Override
    public Cargo find(TrackingId trackingId) {
      return store.get(trackingId);
    }

    @Override
    public List<Cargo> findAll() {
      return new ArrayList<>(store.values());
    }

    @Override
    public void store(Cargo cargo) {
      store.put(cargo.getTrackingId(), cargo);
    }

    @Override
    public TrackingId nextTrackingId() {
      return new TrackingId("TRK" + (++counter));
    }
  }

  private static class FakeLocationRepository implements LocationRepository {
    private final Map<UnLocode, Location> locations = new HashMap<>();

    FakeLocationRepository() {
      for (Location location :
          List.of(SampleLocations.STOCKHOLM, SampleLocations.HELSINKI, SampleLocations.HAMBURG)) {
        locations.put(location.getUnLocode(), location);
      }
    }

    @Override
    public Location find(UnLocode unLocode) {
      return locations.get(unLocode);
    }

    @Override
    public List<Location> findAll() {
      return new ArrayList<>(locations.values());
    }
  }
}
