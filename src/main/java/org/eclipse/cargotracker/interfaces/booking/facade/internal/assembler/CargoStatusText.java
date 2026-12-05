package org.eclipse.cargotracker.interfaces.booking.facade.internal.assembler;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.eclipse.cargotracker.domain.model.cargo.Delivery;
import org.eclipse.cargotracker.domain.model.cargo.TransportStatus;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;

@ApplicationScoped
public class CargoStatusText {

  private static final Map<TransportStatus, Function<Delivery, String>> TRANSPORT_STATUS_TEXTS =
      transportStatusTexts();
  private static final Map<HandlingEvent.Type, BiFunction<String, String, String>>
      HANDLING_EVENT_TEXTS = handlingEventTexts();

  public String forTransportStatus(Delivery delivery) {
    Function<Delivery, String> textBuilder =
        TRANSPORT_STATUS_TEXTS.get(delivery.getTransportStatus());
    return textBuilder == null ? "[Unknown status]" : textBuilder.apply(delivery);
  }

  public String forHandlingEvent(HandlingEvent.Type type, String location, String voyageNumber) {
    BiFunction<String, String, String> textBuilder = HANDLING_EVENT_TEXTS.get(type);
    return textBuilder == null ? "[Unknown]" : textBuilder.apply(location, voyageNumber);
  }

  private static Map<TransportStatus, Function<Delivery, String>> transportStatusTexts() {
    Map<TransportStatus, Function<Delivery, String>> texts = new EnumMap<>(TransportStatus.class);
    texts.put(
        TransportStatus.IN_PORT,
        delivery -> "In port " + delivery.getLastKnownLocation().getName());
    texts.put(
        TransportStatus.ONBOARD_CARRIER,
        delivery ->
            "Onboard voyage " + delivery.getCurrentVoyage().getVoyageNumber().getIdString());
    texts.put(TransportStatus.CLAIMED, delivery -> "Claimed");
    texts.put(TransportStatus.NOT_RECEIVED, delivery -> "Not received");
    texts.put(TransportStatus.UNKNOWN, delivery -> "Unknown");
    return texts;
  }

  private static Map<HandlingEvent.Type, BiFunction<String, String, String>> handlingEventTexts() {
    Map<HandlingEvent.Type, BiFunction<String, String, String>> texts =
        new EnumMap<>(HandlingEvent.Type.class);
    texts.put(
        HandlingEvent.Type.LOAD,
        (location, voyage) -> "Loaded onto voyage " + voyage + " in " + location);
    texts.put(
        HandlingEvent.Type.UNLOAD,
        (location, voyage) -> "Unloaded off voyage " + voyage + " in " + location);
    texts.put(HandlingEvent.Type.RECEIVE, (location, voyage) -> "Received in " + location);
    texts.put(HandlingEvent.Type.CLAIM, (location, voyage) -> "Claimed in " + location);
    texts.put(HandlingEvent.Type.CUSTOMS, (location, voyage) -> "Cleared customs in " + location);
    return texts;
  }
}
