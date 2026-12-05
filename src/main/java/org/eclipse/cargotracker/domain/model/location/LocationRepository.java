package org.eclipse.cargotracker.domain.model.location;

import java.util.List;

public interface LocationRepository {

  /** Returns the matching location, or {@code null} if none exists. */
  Location find(UnLocode unLocode);

  List<Location> findAll();
}
