package org.eclipse.cargotracker.infrastructure.persistence.jpa;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.lang.reflect.Field;
import org.eclipse.cargotracker.domain.model.location.Location;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.junit.jupiter.api.Test;

class JpaLocationRepositoryTest {

  @Test
  void find_whenLocationExists_returnsIt() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    TypedQuery<Location> query = mock(TypedQuery.class);
    Location location = new Location(new UnLocode("USCHI"), "Chicago");
    when(entityManager.createNamedQuery("Location.findByUnLocode", Location.class))
        .thenReturn(query);
    when(query.setParameter("unLocode", new UnLocode("USCHI"))).thenReturn(query);
    when(query.getSingleResult()).thenReturn(location);
    JpaLocationRepository repository = repository(entityManager);

    assertSame(location, repository.find(new UnLocode("USCHI")));
  }

  @Test
  void find_whenLocationDoesNotExist_returnsNull() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    TypedQuery<Location> query = mock(TypedQuery.class);
    when(entityManager.createNamedQuery("Location.findByUnLocode", Location.class))
        .thenReturn(query);
    when(query.setParameter("unLocode", new UnLocode("USCHI"))).thenReturn(query);
    when(query.getSingleResult()).thenThrow(new NoResultException());
    JpaLocationRepository repository = repository(entityManager);

    assertNull(repository.find(new UnLocode("USCHI")));
  }

  private static JpaLocationRepository repository(EntityManager entityManager) throws Exception {
    JpaLocationRepository repository = new JpaLocationRepository();
    Field field = JpaLocationRepository.class.getDeclaredField("entityManager");
    field.setAccessible(true);
    field.set(repository, entityManager);
    return repository;
  }
}
