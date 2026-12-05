package org.eclipse.cargotracker.interfaces.booking.facade;

import java.time.LocalDate;

public interface CargoBookingFacade {

  String bookNewCargo(String origin, String destination, LocalDate arrivalDeadline);

  void changeDestination(String trackingId, String destinationUnLocode);

  void changeDeadline(String trackingId, LocalDate arrivalDeadline);
}
