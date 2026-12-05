package org.eclipse.cargotracker.domain.model.voyage;

import java.util.List;

public interface VoyageRepository {

  /** Returns the matching voyage, or {@code null} if none exists. */
  Voyage find(VoyageNumber voyageNumber);

  List<Voyage> findAll();
}
