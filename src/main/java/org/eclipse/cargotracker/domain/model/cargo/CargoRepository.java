package org.eclipse.cargotracker.domain.model.cargo;

import java.util.List;

public interface CargoRepository {

  /** Returns the matching cargo, or {@code null} if none exists. */
  Cargo find(TrackingId trackingId);

  List<Cargo> findAll();

  void store(Cargo cargo);

  TrackingId nextTrackingId();
}
