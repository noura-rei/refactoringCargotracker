package org.eclipse.cargotracker.application.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.handling.CannotCreateHandlingEventException;
import org.eclipse.cargotracker.domain.model.handling.HandlingEvent;
import org.eclipse.cargotracker.domain.model.handling.HandlingEventFactory;
import org.eclipse.cargotracker.domain.model.handling.HandlingEventRepository;
import org.eclipse.cargotracker.domain.model.handling.HandlingHistory;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.eclipse.cargotracker.domain.model.voyage.VoyageNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SampleDataGeneratorTest {

  @Test
  void loadSampleData_whenAlreadyLoaded_setsFlagAndSkipsSamplePersistence() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    ApplicationSettings settings = new ApplicationSettings();
    settings.setSampleLoaded(true);
    when(entityManager.find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE))
        .thenReturn(settings);
    SampleDataGenerator generator =
        generator(
            entityManager, mock(HandlingEventFactory.class), mock(HandlingEventRepository.class));

    generator.loadSampleData();

    assertTrue(settings.isSampleLoaded());
    verify(entityManager).find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE);
    verify(entityManager, times(0)).persist(any());
  }

  @Test
  void loadSampleData_whenNotLoaded_persistsSampleLocationsVoyagesCargosAndEvents()
      throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    ApplicationSettings settings = new ApplicationSettings();
    when(entityManager.find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE))
        .thenReturn(settings);
    HandlingEventFactory eventFactory = mock(HandlingEventFactory.class);
    when(eventFactory.createHandlingEvent(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            any(TrackingId.class),
            org.mockito.ArgumentMatchers.nullable(VoyageNumber.class),
            any(UnLocode.class),
            any(HandlingEvent.Type.class)))
        .thenReturn(mock(HandlingEvent.class));
    HandlingEventRepository eventRepository = mock(HandlingEventRepository.class);
    when(eventRepository.lookupHandlingHistoryOfCargo(any(TrackingId.class)))
        .thenReturn(HandlingHistory.EMPTY);
    SampleDataGenerator generator = generator(entityManager, eventFactory, eventRepository);

    generator.loadSampleData();

    assertTrue(settings.isSampleLoaded());
    verify(entityManager, times(37)).persist(any());
    verify(eventFactory, times(12))
        .createHandlingEvent(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            any(TrackingId.class),
            org.mockito.ArgumentMatchers.nullable(VoyageNumber.class),
            any(UnLocode.class),
            any(HandlingEvent.Type.class));
    verify(eventRepository, times(3)).lookupHandlingHistoryOfCargo(any(TrackingId.class));
    verify(entityManager, times(1))
        .find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE);
  }

  @Test
  void loadSampleData_whenSettingsMissing_throwsDescriptiveRuntimeException() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    NoResultException cause = new NoResultException("missing settings");
    when(entityManager.find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE))
        .thenThrow(cause);
    SampleDataGenerator generator =
        generator(
            entityManager, mock(HandlingEventFactory.class), mock(HandlingEventRepository.class));

    RuntimeException exception = assertThrows(RuntimeException.class, generator::loadSampleData);

    assertEquals("Could not retrieve application settings.", exception.getMessage());
    assertSame(cause, exception.getCause());
    verify(entityManager, times(0)).persist(any());
  }

  @Test
  void loadSampleData_whenEventCreationFails_wrapsDomainException() throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    when(entityManager.find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE))
        .thenReturn(new ApplicationSettings());
    HandlingEventFactory eventFactory = mock(HandlingEventFactory.class);
    CannotCreateHandlingEventException cause =
        new CannotCreateHandlingEventException(new IllegalArgumentException("invalid event"));
    when(eventFactory.createHandlingEvent(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            any(TrackingId.class),
            org.mockito.ArgumentMatchers.nullable(VoyageNumber.class),
            any(UnLocode.class),
            any(HandlingEvent.Type.class)))
        .thenThrow(cause);
    SampleDataGenerator generator =
        generator(entityManager, eventFactory, mock(HandlingEventRepository.class));

    RuntimeException exception = assertThrows(RuntimeException.class, generator::loadSampleData);

    assertSame(cause, exception.getCause());
    verify(entityManager, times(19)).persist(any());
  }

  @ParameterizedTest
  @ValueSource(ints = {4, 8})
  void loadSampleData_whenLaterCargoEventCreationFails_wrapsDomainException(int failingCall)
      throws Exception {
    EntityManager entityManager = mock(EntityManager.class);
    when(entityManager.find(ApplicationSettings.class, 1L, LockModeType.PESSIMISTIC_WRITE))
        .thenReturn(new ApplicationSettings());
    HandlingEventFactory eventFactory = mock(HandlingEventFactory.class);
    CannotCreateHandlingEventException cause =
        new CannotCreateHandlingEventException(new IllegalArgumentException("invalid event"));
    AtomicInteger invocationCount = new AtomicInteger();
    when(eventFactory.createHandlingEvent(
            any(LocalDateTime.class),
            any(LocalDateTime.class),
            any(TrackingId.class),
            org.mockito.ArgumentMatchers.nullable(VoyageNumber.class),
            any(UnLocode.class),
            any(HandlingEvent.Type.class)))
        .thenAnswer(
            invocation -> {
              if (invocationCount.incrementAndGet() == failingCall) {
                throw cause;
              }
              return mock(HandlingEvent.class);
            });
    HandlingEventRepository eventRepository = mock(HandlingEventRepository.class);
    when(eventRepository.lookupHandlingHistoryOfCargo(any(TrackingId.class)))
        .thenReturn(HandlingHistory.EMPTY);
    SampleDataGenerator generator = generator(entityManager, eventFactory, eventRepository);

    RuntimeException exception = assertThrows(RuntimeException.class, generator::loadSampleData);

    assertSame(cause, exception.getCause());
    assertEquals(failingCall, invocationCount.get());
  }

  private static SampleDataGenerator generator(
      EntityManager entityManager,
      HandlingEventFactory eventFactory,
      HandlingEventRepository eventRepository)
      throws Exception {
    SampleDataGenerator generator = new SampleDataGenerator();
    setField(generator, "logger", mock(Logger.class));
    setField(generator, "entityManager", entityManager);
    setField(generator, "handlingEventFactory", eventFactory);
    setField(generator, "handlingEventRepository", eventRepository);
    return generator;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
