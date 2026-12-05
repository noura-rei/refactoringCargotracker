package org.eclipse.cargotracker.domain.model.handling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HAMBURG;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.HONGKONG;
import static org.eclipse.cargotracker.domain.model.location.SampleLocations.STOCKHOLM;
import static org.eclipse.cargotracker.domain.model.voyage.SampleVoyages.CM001;
import static org.eclipse.cargotracker.domain.model.voyage.SampleVoyages.CM002;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.cargo.Delivery;
import org.eclipse.cargotracker.domain.model.cargo.HandlingActivity;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.Leg;
import org.eclipse.cargotracker.domain.model.cargo.RouteSpecification;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.cargo.TransportStatus;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent.Type;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests (no container) for the behavior now carried by HandlingEvent.Type. */
class HandlingEventTypeTest {

  private static final LocalDateTime NOW = LocalDateTime.now();

  private Cargo cargo;
  private Itinerary itinerary; // Stockholm -(CM001)-> Hamburg -(CM002)-> Hong Kong

  @BeforeEach
  void setUp() {
    cargo =
        new Cargo(
            new TrackingId("TEST1"),
            new RouteSpecification(STOCKHOLM, HONGKONG, LocalDate.now().plusMonths(3)));
    itinerary =
        new Itinerary(
            List.of(
                new Leg(CM001, STOCKHOLM, HAMBURG, NOW.plusDays(1), NOW.plusDays(2)),
                new Leg(CM002, HAMBURG, HONGKONG, NOW.plusDays(3), NOW.plusDays(10))));
  }

  private HandlingEvent event(Type type, Location location, Voyage voyage) {
    return voyage == null
        ? new HandlingEvent(cargo, NOW, NOW, type, location)
        : new HandlingEvent(cargo, NOW, NOW, type, location, voyage);
  }

  // ---------- transportStatus() ----------

  @Test
  void transportStatusDependsOnType() {
    assertThat(Type.LOAD.transportStatus()).isEqualTo(TransportStatus.ONBOARD_CARRIER);
    assertThat(Type.UNLOAD.transportStatus()).isEqualTo(TransportStatus.IN_PORT);
    assertThat(Type.RECEIVE.transportStatus()).isEqualTo(TransportStatus.IN_PORT);
    assertThat(Type.CUSTOMS.transportStatus()).isEqualTo(TransportStatus.IN_PORT);
    assertThat(Type.CLAIM.transportStatus()).isEqualTo(TransportStatus.CLAIMED);
  }

  // ---------- isExpected (through Itinerary) ----------

  @Test
  void loadIsExpectedOnlyAtALegLoadLocationWithItsVoyage() {
    assertThat(itinerary.isExpected(event(Type.LOAD, STOCKHOLM, CM001))).isTrue();
    assertThat(itinerary.isExpected(event(Type.LOAD, HAMBURG, CM001))).isFalse();
    assertThat(itinerary.isExpected(event(Type.LOAD, STOCKHOLM, CM002))).isFalse();
  }

  @Test
  void unloadIsExpectedOnlyAtALegUnloadLocationWithItsVoyage() {
    assertThat(itinerary.isExpected(event(Type.UNLOAD, HAMBURG, CM001))).isTrue();
    assertThat(itinerary.isExpected(event(Type.UNLOAD, STOCKHOLM, CM001))).isFalse();
  }

  @Test
  void receiveIsExpectedOnlyAtTheFirstLoadLocation() {
    assertThat(itinerary.isExpected(event(Type.RECEIVE, STOCKHOLM, null))).isTrue();
    assertThat(itinerary.isExpected(event(Type.RECEIVE, HAMBURG, null))).isFalse();
  }

  @Test
  void claimIsExpectedOnlyAtTheFinalUnloadLocation() {
    assertThat(itinerary.isExpected(event(Type.CLAIM, HONGKONG, null))).isTrue();
    assertThat(itinerary.isExpected(event(Type.CLAIM, HAMBURG, null))).isFalse();
  }

  @Test
  void customsIsAlwaysExpected() {
    assertThat(itinerary.isExpected(event(Type.CUSTOMS, HAMBURG, null))).isTrue();
  }

  @Test
  void anyEventIsExpectedWhenTheItineraryIsEmpty() {
    assertThat(Itinerary.EMPTY_ITINERARY.isExpected(event(Type.CLAIM, HAMBURG, null))).isTrue();
  }

  // ---------- nextExpectedActivity() ----------

  @Test
  void afterReceiveTheCargoShouldBeLoadedOnTheFirstLeg() {
    HandlingActivity next =
        Type.RECEIVE.nextExpectedActivity(event(Type.RECEIVE, STOCKHOLM, null), itinerary);

    assertThat(next).isEqualTo(new HandlingActivity(Type.LOAD, STOCKHOLM, CM001));
  }

  @Test
  void afterLoadTheCargoShouldBeUnloadedAtTheEndOfTheLeg() {
    HandlingActivity next =
        Type.LOAD.nextExpectedActivity(event(Type.LOAD, STOCKHOLM, CM001), itinerary);

    assertThat(next).isEqualTo(new HandlingActivity(Type.UNLOAD, HAMBURG, CM001));
  }

  @Test
  void afterUnloadInTheMiddleTheCargoShouldBeLoadedOnTheNextLeg() {
    HandlingActivity next =
        Type.UNLOAD.nextExpectedActivity(event(Type.UNLOAD, HAMBURG, CM001), itinerary);

    assertThat(next).isEqualTo(new HandlingActivity(Type.LOAD, HAMBURG, CM002));
  }

  @Test
  void afterTheFinalUnloadTheCargoShouldBeClaimed() {
    HandlingActivity next =
        Type.UNLOAD.nextExpectedActivity(event(Type.UNLOAD, HONGKONG, CM002), itinerary);

    assertThat(next).isEqualTo(new HandlingActivity(Type.CLAIM, HONGKONG));
  }

  @Test
  void nothingIsExpectedAfterClaimOrCustoms() {
    assertThat(Type.CLAIM.nextExpectedActivity(event(Type.CLAIM, HONGKONG, null), itinerary))
        .isEqualTo(Delivery.NO_ACTIVITY);
    assertThat(Type.CUSTOMS.nextExpectedActivity(event(Type.CUSTOMS, HAMBURG, null), itinerary))
        .isEqualTo(Delivery.NO_ACTIVITY);
  }
}
