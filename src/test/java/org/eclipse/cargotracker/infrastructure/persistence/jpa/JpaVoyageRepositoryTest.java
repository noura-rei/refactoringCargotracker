package org.eclipse.cargotracker.infrastructure.persistence.jpa;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.lang.reflect.Field;
import org.eclipse.cargotracker.domain.model.voyage.Voyage;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;

class JpaVoyageRepositoryTest {

  @Test
  void find_whenVoyageExists_returnsIt() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    TypedQuery<Voyage> query = mock(TypedQuery.class);
    Voyage voyage = mock(Voyage.class);
    when(entityManager.createNamedQuery("Voyage.findByVoyageNumber", Voyage.class))
        .thenReturn(query);
    when(query.setParameter("voyageNumber", new VoyageNumber("V001"))).thenReturn(query);
    when(query.getSingleResult()).thenReturn(voyage);
    JpaVoyageRepository repository = repository(entityManager);

    assertSame(voyage, repository.find(new VoyageNumber("V001")));
  }

  @Test
  void find_whenVoyageDoesNotExist_returnsNull() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    TypedQuery<Voyage> query = mock(TypedQuery.class);
    when(entityManager.createNamedQuery("Voyage.findByVoyageNumber", Voyage.class))
        .thenReturn(query);
    when(query.setParameter("voyageNumber", new VoyageNumber("V001"))).thenReturn(query);
    when(query.getSingleResult()).thenThrow(new NoResultException());
    JpaVoyageRepository repository = repository(entityManager);

    assertNull(repository.find(new VoyageNumber("V001")));
  }

  private static JpaVoyageRepository repository(EntityManager entityManager) throws Exception {
    JpaVoyageRepository repository = new JpaVoyageRepository();
    Field field = JpaVoyageRepository.class.getDeclaredField("entityManager");
    field.setAccessible(true);
    field.set(repository, entityManager);
    return repository;
  }
}
