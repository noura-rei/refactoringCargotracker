package org.eclipse.cargotracker.domain.model.cargo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HAMBURG;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HONGKONG;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.NEWYORK;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.STOCKHOLM;
import static org.eclipse.cargotracker.domain.model.voyage.SampleVoyages.CM001;
import static org.eclipse.cargotracker.domain.model.voyage.SampleVoyages.CM002;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.handling.HandlingHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests (no container) for the Cargo aggregate and the Delivery derived from it. */
class CargoRefactoringTest {

  private static final LocalDateTime NOW = LocalDateTime.now();
  private static final LocalDate DEADLINE = LocalDate.now().plusMonths(3);

  private Cargo cargo;
  private Itinerary itinerary;

  @BeforeEach
  void setUp() {
    cargo =
        new Cargo(new TrackingId("TEST2"), new RouteSpecification(STOCKHOLM, HONGKONG, DEADLINE));
    itinerary =
        new Itinerary(
            List.of(
                new Leg(CM001, STOCKHOLM, HAMBURG, NOW.plusDays(1), NOW.plusDays(2)),
                new Leg(CM002, HAMBURG, HONGKONG, NOW.plusDays(3), NOW.plusDays(10))));
  }

  // ---------- construction (regression test for the initialization-order fix) ----------

  @Test
  void aNewCargoIsNotRoutedAndNotReceived() {
    assertThat(cargo.getItinerary()).isEqualTo(Itinerary.EMPTY_ITINERARY);
    assertThat(cargo.getDelivery().getRoutingStatus()).isEqualTo(RoutingStatus.NOT_ROUTED);
    assertThat(cargo.getDelivery().getTransportStatus()).isEqualTo(TransportStatus.NOT_RECEIVED);
  }

  // ---------- changeDestination / changeArrivalDeadline ----------

  @Test
  void changeDestinationOnlyChangesTheDestination() {
    cargo.changeDestination(NEWYORK);

    assertThat(cargo.getRouteSpecification().getDestination()).isEqualTo(NEWYORK);
    assertThat(cargo.getOrigin()).isEqualTo(STOCKHOLM);
    assertThat(cargo.getRouteSpecification().getArrivalDeadline()).isEqualTo(DEADLINE);
  }

  @Test
  void changeArrivalDeadlineOnlyChangesTheDeadline() {
    LocalDate later = DEADLINE.plusMonths(1);

    cargo.changeArrivalDeadline(later);

    assertThat(cargo.getRouteSpecification().getArrivalDeadline()).isEqualTo(later);
    assertThat(cargo.getRouteSpecification().getDestination()).isEqualTo(HONGKONG);
    assertThat(cargo.getOrigin()).isEqualTo(STOCKHOLM);
  }

  @Test
  void changingTheDestinationOfARoutedCargoMakesItMisrouted() {
    cargo.assignToRoute(itinerary);
    assertThat(cargo.getDelivery().getRoutingStatus()).isEqualTo(RoutingStatus.ROUTED);

    cargo.changeDestination(NEWYORK);

    assertThat(cargo.getDelivery().getRoutingStatus()).isEqualTo(RoutingStatus.MISROUTED);
  }

  @Test
  void changeMethodsRejectNull() {
    assertThrows(NullPointerException.class, () -> cargo.changeDestination(null));
    assertThrows(NullPointerException.class, () -> cargo.changeArrivalDeadline(null));
  }

  @Test
  void routeSpecificationWithersReturnNewInstances() {
    RouteSpecification original = cargo.getRouteSpecification();

    RouteSpecification changed = original.withDestination(NEWYORK);

    assertThat(changed).isNotSameAs(original);
    assertThat(original.getDestination()).isEqualTo(HONGKONG); // original untouched
  }

  // ---------- delivery progress (uses the polymorphic Type) ----------

  @Test
  void afterReceiveTheCargoIsInPortAndShouldBeLoaded() {
    cargo.assignToRoute(itinerary);

    cargo.deriveDeliveryProgress(
        history(new HandlingEvent(cargo, NOW, NOW, HandlingEvent.Type.RECEIVE, STOCKHOLM)));

    Delivery delivery = cargo.getDelivery();
    assertThat(delivery.getTransportStatus()).isEqualTo(TransportStatus.IN_PORT);
    assertThat(delivery.isMisdirected()).isFalse();
    assertThat(delivery.getNextExpectedActivity())
        .isEqualTo(new HandlingActivity(HandlingEvent.Type.LOAD, STOCKHOLM, CM001));
  }

  @Test
  void afterLoadTheCargoIsOnboardTheCarrier() {
    cargo.assignToRoute(itinerary);

    cargo.deriveDeliveryProgress(
        history(new HandlingEvent(cargo, NOW, NOW, HandlingEvent.Type.LOAD, STOCKHOLM, CM001)));

    Delivery delivery = cargo.getDelivery();
    assertThat(delivery.getTransportStatus()).isEqualTo(TransportStatus.ONBOARD_CARRIER);
    assertThat(delivery.getCurrentVoyage()).isEqualTo(CM001);
    assertThat(delivery.getNextExpectedActivity())
        .isEqualTo(new HandlingActivity(HandlingEvent.Type.UNLOAD, HAMBURG, CM001));
  }

  @Test
  void anUnexpectedEventMakesTheCargoMisdirectedWithNoNextActivity() {
    cargo.assignToRoute(itinerary);

    // CM001 is never unloaded at Hong Kong in this itinerary.
    cargo.deriveDeliveryProgress(
        history(new HandlingEvent(cargo, NOW, NOW, HandlingEvent.Type.UNLOAD, HONGKONG, CM001)));

    assertThat(cargo.getDelivery().isMisdirected()).isTrue();
    assertThat(cargo.getDelivery().getNextExpectedActivity()).isEqualTo(Delivery.NO_ACTIVITY);
  }

  private static HandlingHistory history(HandlingEvent... events) {
    return new HandlingHistory(List.of(events));
  }
}
