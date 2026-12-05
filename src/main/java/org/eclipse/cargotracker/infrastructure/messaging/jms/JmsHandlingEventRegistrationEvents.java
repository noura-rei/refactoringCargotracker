package org.eclipse.cargotracker.infrastructure.messaging.jms;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jms.Destination;
import java.io.Serializable;
import org.eclipse.cargotracker.application.HandlingEventRegistrationAttempt;
import org.eclipse.cargotracker.application.HandlingEventRegistrationEvents;

@ApplicationScoped
public class JmsHandlingEventRegistrationEvents
    implements HandlingEventRegistrationEvents, Serializable {

  private static final long serialVersionUID = 1L;
  private static final long TIME_TO_LIVE_MILLIS = 1000;

  @Resource(lookup = "java:app/jms/HandlingEventRegistrationAttemptQueue")
  private Destination handlingEventQueue;

  @Inject private JmsEventSender eventSender;

  @Override
  public void receivedHandlingEventRegistrationAttempt(HandlingEventRegistrationAttempt attempt) {
    eventSender.send(
        handlingEventQueue,
        attempt,
        "Received handling event registration attempt {0}",
        TIME_TO_LIVE_MILLIS);
  }
}
