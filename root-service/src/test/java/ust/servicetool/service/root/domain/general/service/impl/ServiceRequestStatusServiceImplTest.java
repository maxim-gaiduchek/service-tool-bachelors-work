package ust.servicetool.service.root.domain.general.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestStatusTestData.createTestServiceRequestStatus;

class ServiceRequestStatusServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ServiceRequestStatusServiceImpl serviceRequestStatusService;

    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;

    private ServiceRequestStatus firstStatus;
    private ServiceRequestStatus secondStatus;
    private ServiceRequestStatus deletedStatus;

    @BeforeEach
    void setUp() {
        serviceRequestStatusRepository.deleteAll();

        firstStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false)
        );
        secondStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(2, ServiceRequestStatusGroup.IN_PROGRESS, false, false, false)
        );
        deletedStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(3, ServiceRequestStatusGroup.SUCCESSFUL, true, false, false)
        );
    }

    @AfterEach
    void tearDown() {
        serviceRequestStatusRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnStatus_whenStatusExists() {
        var result = serviceRequestStatusService.findById(firstStatus.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ServiceRequestStatus::getId)
                .isEqualTo(firstStatus.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenStatusDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstStatus.getId(),
                secondStatus.getId(),
                deletedStatus.getId()
        );

        assertThatThrownBy(() -> serviceRequestStatusService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getDefaultStatus_shouldReturnDefaultStatus() {
        var result = serviceRequestStatusService.getDefaultStatus();

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(firstStatus.getId());
        assertThat(result.getDefaultFlag()).isTrue();
    }

    @Test
    void getEmergencyStatus_shouldReturnEmergencyStatus() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus.setEmergencyFlag(true);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var result = serviceRequestStatusService.getEmergencyStatus();

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(secondStatus.getId());
        assertThat(result.getEmergencyFlag()).isTrue();
    }

    @Test
    void findAll_shouldReturnOnlyNonDeletedStatuses() {
        var result = serviceRequestStatusService.findAll();

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestStatus::getId)
                .containsExactlyInAnyOrder(firstStatus.getId(), secondStatus.getId());

        assertThat(result)
                .extracting(ServiceRequestStatus::getDeleted)
                .containsOnly(false);
    }

    @Test
    void findAllByIds_shouldReturnAllFoundStatuses() {
        var ids = List.of(firstStatus.getId(), secondStatus.getId());

        var result = serviceRequestStatusService.findAllByIds(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestStatus::getId)
                .containsExactlyInAnyOrder(firstStatus.getId(), secondStatus.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoStatusesExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstStatus.getId(),
                secondStatus.getId(),
                deletedStatus.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstStatus.getId(),
                secondStatus.getId(),
                deletedStatus.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = serviceRequestStatusService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllStatuses_whenAllStatusesExist() {
        var ids = List.of(firstStatus.getId(), secondStatus.getId());

        var result = serviceRequestStatusService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestStatus::getId)
                .containsExactlyInAnyOrder(firstStatus.getId(), secondStatus.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyStatusDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstStatus.getId(),
                secondStatus.getId(),
                deletedStatus.getId()
        );
        var ids = List.of(firstStatus.getId(), nonExistingId);

        assertThatThrownBy(() -> serviceRequestStatusService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateStatus_whenNamesAreUnique() {
        var dto = ServiceRequestStatusDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New status",
                        LanguageCode.CZ, "Novy stav"
                )))
                .statusGroup(ServiceRequestStatusGroup.PENDING)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New description",
                        LanguageCode.CZ, "Novy popis"
                )))
                .deleted(true)
                .defaultFlag(false)
                .emergencyFlag(false)
                .build();

        var created = serviceRequestStatusService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getNames()).isEqualTo(dto.getNames());
        assertThat(created.getStatusGroup()).isEqualTo(dto.getStatusGroup());
        assertThat(created.getDescriptions()).isEqualTo(dto.getDescriptions());
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getDefaultFlag()).isFalse();
        assertThat(created.getEmergencyFlag()).isFalse();

        var persisted = serviceRequestStatusRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(status -> {
                    assertThat(status.getNames()).isEqualTo(dto.getNames());
                    assertThat(status.getStatusGroup()).isEqualTo(dto.getStatusGroup());
                    assertThat(status.getDescriptions()).isEqualTo(dto.getDescriptions());
                    assertThat(status.getDeleted()).isFalse();
                    assertThat(status.getDefaultFlag()).isFalse();
                    assertThat(status.getEmergencyFlag()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenLocalizedNameAlreadyExists() {
        var dto = ServiceRequestStatusDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, firstStatus.getNames().get(LanguageCode.EN)
                )))
                .statusGroup(ServiceRequestStatusGroup.PENDING)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .build();

        assertThatThrownBy(() -> serviceRequestStatusService.create(dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldThrowValidationException_whenStatusWithFlagIsNotPending() {
        var dto = ServiceRequestStatusDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New flagged status"
                )))
                .statusGroup(ServiceRequestStatusGroup.IN_PROGRESS)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .defaultFlag(true)
                .build();

        assertThatThrownBy(() -> serviceRequestStatusService.create(dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldResetPreviousDefaultFlag_whenNewDefaultStatusIsCreated() {
        var dto = ServiceRequestStatusDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New default status"
                )))
                .statusGroup(ServiceRequestStatusGroup.PENDING)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .defaultFlag(true)
                .build();

        var created = serviceRequestStatusService.create(dto);

        assertThat(created.getDefaultFlag()).isTrue();

        var updatedFirstStatus = serviceRequestStatusRepository.findById(firstStatus.getId());
        assertThat(updatedFirstStatus)
                .isPresent()
                .get()
                .extracting(ServiceRequestStatus::getDefaultFlag)
                .isEqualTo(false);
    }

    @Test
    void create_shouldResetPreviousEmergencyFlag_whenNewEmergencyStatusIsCreated() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus.setEmergencyFlag(true);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var dto = ServiceRequestStatusDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New emergency status"
                )))
                .statusGroup(ServiceRequestStatusGroup.PENDING)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .emergencyFlag(true)
                .build();

        var created = serviceRequestStatusService.create(dto);

        assertThat(created.getEmergencyFlag()).isTrue();

        var updatedSecondStatus = serviceRequestStatusRepository.findById(secondStatus.getId());
        assertThat(updatedSecondStatus)
                .isPresent()
                .get()
                .extracting(ServiceRequestStatus::getEmergencyFlag)
                .isEqualTo(false);
    }

    @Test
    void update_shouldUpdateStatus_whenDataIsValid() {
        var dto = ServiceRequestStatusDto.builder()
                .id(firstStatus.getId())
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated status",
                        LanguageCode.CZ, "Aktualizovany stav"
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated description",
                        LanguageCode.CZ, "Aktualizovany popis"
                )))
                .defaultFlag(false)
                .emergencyFlag(false)
                .build();

        var updated = serviceRequestStatusService.update(firstStatus.getId(), dto);

        assertThat(updated.getId()).isEqualTo(firstStatus.getId());
        assertThat(updated.getNames()).isEqualTo(dto.getNames());
        assertThat(updated.getDescriptions()).isEqualTo(dto.getDescriptions());
        assertThat(updated.getStatusGroup()).isEqualTo(firstStatus.getStatusGroup());
        assertThat(updated.getDeleted()).isEqualTo(firstStatus.getDeleted());

        var persisted = serviceRequestStatusRepository.findById(firstStatus.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(status -> {
                    assertThat(status.getId()).isEqualTo(firstStatus.getId());
                    assertThat(status.getNames()).isEqualTo(dto.getNames());
                    assertThat(status.getDescriptions()).isEqualTo(dto.getDescriptions());
                    assertThat(status.getStatusGroup()).isEqualTo(firstStatus.getStatusGroup());
                    assertThat(status.getDeleted()).isEqualTo(firstStatus.getDeleted());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenStatusDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstStatus.getId(),
                secondStatus.getId(),
                deletedStatus.getId()
        );
        var dto = ServiceRequestStatusDto.builder()
                .id(nonExistingId)
                .names(new EnumMap<>(Map.of(LanguageCode.EN, "Updated status")))
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        assertThatThrownBy(() -> serviceRequestStatusService.update(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenLocalizedNameAlreadyExistsForAnotherStatus() {
        var id = firstStatus.getId();
        var dto = ServiceRequestStatusDto.builder()
                .id(id)
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, secondStatus.getNames().get(LanguageCode.EN)
                )))
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        assertThatThrownBy(() -> serviceRequestStatusService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenStatusWithFlagIsNotPending() {
        var id = secondStatus.getId();
        var dto = ServiceRequestStatusDto.builder()
                .id(id)
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated flagged status"
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated description"
                )))
                .defaultFlag(true)
                .build();

        assertThatThrownBy(() -> serviceRequestStatusService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldResetPreviousDefaultFlag_whenDefaultFlagIsMoved() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var id = secondStatus.getId();
        var dto = ServiceRequestStatusDto.builder()
                .id(id)
                .names(new EnumMap<>(secondStatus.getNames()))
                .descriptions(new EnumMap<>(secondStatus.getDescriptions()))
                .defaultFlag(true)
                .build();

        var updated = serviceRequestStatusService.update(id, dto);

        assertThat(updated.getDefaultFlag()).isTrue();

        var updatedFirstStatus = serviceRequestStatusRepository.findById(firstStatus.getId()).orElseThrow();
        assertThat(updatedFirstStatus.getDefaultFlag()).isFalse();
    }

    @Test
    void updateDefaultFlag_shouldSetDefaultFlagToTrue() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var id = secondStatus.getId();
        var updated = serviceRequestStatusService.updateDefaultFlag(id, true);

        assertThat(updated.getDefaultFlag()).isTrue();

        var updatedFirstStatus = serviceRequestStatusRepository.findById(firstStatus.getId()).orElseThrow();
        assertThat(updatedFirstStatus.getDefaultFlag()).isFalse();
    }

    @Test
    void updateDefaultFlag_shouldThrowValidationException_whenDefaultFlagIsFalse() {
        var id = firstStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.updateDefaultFlag(id, false))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void updateDefaultFlag_shouldThrowValidationException_whenStatusGroupIsNotPending() {
        var id = secondStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.updateDefaultFlag(id, true))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void updateEmergencyFlag_shouldSetEmergencyFlagToTrue() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var id = secondStatus.getId();
        var updated = serviceRequestStatusService.updateEmergencyFlag(id, true);

        assertThat(updated.getEmergencyFlag()).isTrue();
    }

    @Test
    void updateEmergencyFlag_shouldThrowValidationException_whenEmergencyFlagIsFalse() {
        var id = firstStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.updateEmergencyFlag(id, false))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void updateEmergencyFlag_shouldThrowValidationException_whenStatusGroupIsNotPending() {
        var id = secondStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.updateEmergencyFlag(id, true))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldMarkStatusAsDeleted_whenStatusIsNotDefaultOrEmergency() {
        var id = secondStatus.getId();

        serviceRequestStatusService.delete(id);

        var updated = serviceRequestStatusRepository.findById(id);

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(ServiceRequestStatus::getDeleted)
                .isEqualTo(true);
    }

    @Test
    void delete_shouldThrowValidationException_whenStatusIsDefault() {
        var id = firstStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.delete(id))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldThrowValidationException_whenStatusIsEmergency() {
        secondStatus.setStatusGroup(ServiceRequestStatusGroup.PENDING);
        secondStatus.setEmergencyFlag(true);
        secondStatus = serviceRequestStatusRepository.save(secondStatus);

        var id = secondStatus.getId();

        assertThatThrownBy(() -> serviceRequestStatusService.delete(id))
                .isInstanceOf(ValidationException.class);
    }
}
