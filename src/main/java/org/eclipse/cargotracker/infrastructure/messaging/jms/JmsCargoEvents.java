package org.eclipse.cargotracker.infrastructure.messaging.jms;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.Destination;
import java.io.Serializable;
import org.eclipse.cargotracker.application.CargoEvents;
import org.eclipse.cargotracker.domain.model.cargo.Cargo;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;

@ApplicationScoped
public class JmsCargoEvents implements CargoEvents, Serializable {

  private static final long serialVersionUID = 1L;
  private static final long NO_TIME_TO_LIVE = 0;

  @Resource(lookup = "java:app/jms/CargoHandledQueue")
  private Destination cargoHandledQueue;

  @Resource(lookup = "java:app/jms/MisdirectedCargoQueue")
  private Destination misdirectedCargoQueue;

  @Resource(lookup = "java:app/jms/DeliveredCargoQueue")
  private Destination deliveredCargoQueue;

  @Inject private JmsEventSender eventSender;

  @Override
  public void cargoWasHandled(HandlingEvent event) {
    Cargo cargo = event.getCargo();
    eventSender.send(
        cargoHandledQueue,
        cargo.getTrackingId().getIdString(),
        "Cargo was handled {0}",
        NO_TIME_TO_LIVE);
  }

  @Override
  public void cargoWasMisdirected(Cargo cargo) {
    eventSender.send(
        misdirectedCargoQueue,
        cargo.getTrackingId().getIdString(),
        "Cargo was misdirected {0}",
        NO_TIME_TO_LIVE);
  }

  @Override
  public void cargoHasArrived(Cargo cargo) {
    eventSender.send(
        deliveredCargoQueue,
        cargo.getTrackingId().getIdString(),
        "Cargo has arrived {0}",
        NO_TIME_TO_LIVE);
  }
}
