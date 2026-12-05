package org.eclipse.cargotracker.javafx.model;

import java.time.LocalDate;

/** Read-only data shown by the view (the "M" of MVC, together with CargoListModel). */
public record CargoSummary(
    String trackingId, String origin, String destination, LocalDate arrivalDeadline) {}
