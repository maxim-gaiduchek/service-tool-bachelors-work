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
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.exception.code.ServiceRequestTypeExceptionCode;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestTypeTestData.createTestServiceRequestType;

class ServiceRequestTypeServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private ServiceRequestTypeServiceImpl serviceRequestTypeService;

    @Autowired
    private ServiceRequestTypeRepository serviceRequestTypeRepository;

    private ServiceRequestType firstType;
    private ServiceRequestType secondType;
    private ServiceRequestType deletedType;

    @BeforeEach
    void setUp() {
        serviceRequestTypeRepository.deleteAll();

        firstType = serviceRequestTypeRepository.save(
                createTestServiceRequestType(1, false, true)
        );
        secondType = serviceRequestTypeRepository.save(
                createTestServiceRequestType(2, false, false)
        );
        deletedType = serviceRequestTypeRepository.save(
                createTestServiceRequestType(3, true, false)
        );
    }

    @AfterEach
    void tearDown() {
        serviceRequestTypeRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnType_whenTypeExists() {
        var result = serviceRequestTypeService.findById(firstType.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ServiceRequestType::getId)
                .isEqualTo(firstType.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstType.getId(),
                secondType.getId(),
                deletedType.getId()
        );

        assertThatThrownBy(() -> serviceRequestTypeService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getEmergencyType_shouldReturnEmergencyType() {
        var result = serviceRequestTypeService.getEmergencyType();

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(firstType.getId());
        assertThat(result.getEmergencyFlag()).isTrue();
    }

    @Test
    void findAll_shouldReturnOnlyNonDeletedTypes() {
        var result = serviceRequestTypeService.findAll();

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestType::getId)
                .containsExactlyInAnyOrder(firstType.getId(), secondType.getId());

        assertThat(result)
                .extracting(ServiceRequestType::getDeleted)
                .containsOnly(false);
    }

    @Test
    void findAllByIds_shouldReturnAllFoundTypes() {
        var ids = List.of(firstType.getId(), secondType.getId());

        var result = serviceRequestTypeService.findAllByIds(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestType::getId)
                .containsExactlyInAnyOrder(firstType.getId(), secondType.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoTypesExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstType.getId(),
                secondType.getId(),
                deletedType.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstType.getId(),
                secondType.getId(),
                deletedType.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = serviceRequestTypeService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllTypes_whenAllTypesExist() {
        var ids = List.of(firstType.getId(), secondType.getId());

        var result = serviceRequestTypeService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequestType::getId)
                .containsExactlyInAnyOrder(firstType.getId(), secondType.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstType.getId(),
                secondType.getId(),
                deletedType.getId()
        );
        var ids = List.of(firstType.getId(), nonExistingId);

        assertThatThrownBy(() -> serviceRequestTypeService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateType_whenNamesAreUnique() {
        var dto = ServiceRequestTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New type",
                        LanguageCode.CZ, "Novy typ"
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New description",
                        LanguageCode.CZ, "Novy popis"
                )))
                .deleted(true)
                .emergencyFlag(false)
                .build();

        var created = serviceRequestTypeService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getNames()).isEqualTo(dto.getNames());
        assertThat(created.getDescriptions()).isEqualTo(dto.getDescriptions());
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getEmergencyFlag()).isFalse();

        var persisted = serviceRequestTypeRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(type -> {
                    assertThat(type.getNames()).isEqualTo(dto.getNames());
                    assertThat(type.getDescriptions()).isEqualTo(dto.getDescriptions());
                    assertThat(type.getDeleted()).isFalse();
                    assertThat(type.getEmergencyFlag()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenLocalizedNameAlreadyExists() {
        var dto = ServiceRequestTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, firstType.getNames().get(LanguageCode.EN)
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .build();

        assertThatThrownBy(() -> serviceRequestTypeService.create(dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldResetPreviousEmergencyFlag_whenNewEmergencyTypeIsCreated() {
        var dto = ServiceRequestTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New emergency type"
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .emergencyFlag(true)
                .build();

        var created = serviceRequestTypeService.create(dto);

        assertThat(created.getEmergencyFlag()).isTrue();

        var updatedFirstType = serviceRequestTypeRepository.findById(firstType.getId());
        assertThat(updatedFirstType)
                .isPresent()
                .get()
                .extracting(ServiceRequestType::getEmergencyFlag)
                .isEqualTo(false);
    }

    @Test
    void update_shouldUpdateType_whenDataIsValid() {
        var dto = ServiceRequestTypeDto.builder()
                .id(firstType.getId())
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated type",
                        LanguageCode.CZ, "Aktualizovany typ"
                )))
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated description",
                        LanguageCode.CZ, "Aktualizovany popis"
                )))
                .deleted(true)
                .emergencyFlag(false)
                .build();

        var updated = serviceRequestTypeService.update(firstType.getId(), dto);

        assertThat(updated.getId()).isEqualTo(firstType.getId());
        assertThat(updated.getNames()).isEqualTo(dto.getNames());
        assertThat(updated.getDescriptions()).isEqualTo(dto.getDescriptions());
        assertThat(updated.getDeleted()).isEqualTo(firstType.getDeleted());
        assertThat(updated.getEmergencyFlag()).isFalse();

        var persisted = serviceRequestTypeRepository.findById(firstType.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(type -> {
                    assertThat(type.getId()).isEqualTo(firstType.getId());
                    assertThat(type.getNames()).isEqualTo(dto.getNames());
                    assertThat(type.getDescriptions()).isEqualTo(dto.getDescriptions());
                    assertThat(type.getDeleted()).isEqualTo(firstType.getDeleted());
                    assertThat(type.getEmergencyFlag()).isFalse();
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstType.getId(),
                secondType.getId(),
                deletedType.getId()
        );
        var dto = ServiceRequestTypeDto.builder()
                .id(nonExistingId)
                .names(new EnumMap<>(Map.of(LanguageCode.EN, "Updated type")))
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        assertThatThrownBy(() -> serviceRequestTypeService.update(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenLocalizedNameAlreadyExistsForAnotherType() {
        var id = firstType.getId();
        var dto = ServiceRequestTypeDto.builder()
                .id(id)
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, secondType.getNames().get(LanguageCode.EN)
                )))
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        assertThatThrownBy(() -> serviceRequestTypeService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldResetPreviousEmergencyFlag_whenEmergencyFlagIsMoved() {
        var id = secondType.getId();
        var dto = ServiceRequestTypeDto.builder()
                .id(id)
                .names(new EnumMap<>(secondType.getNames()))
                .descriptions(new EnumMap<>(secondType.getDescriptions()))
                .emergencyFlag(true)
                .build();

        var updated = serviceRequestTypeService.update(id, dto);

        assertThat(updated.getEmergencyFlag()).isTrue();

        var updatedFirstType = serviceRequestTypeRepository.findById(firstType.getId());
        assertThat(updatedFirstType)
                .isPresent()
                .get()
                .extracting(ServiceRequestType::getEmergencyFlag)
                .isEqualTo(false);
    }

    @Test
    void updateEmergencyFlag_shouldSetEmergencyFlagToTrue() {
        var id = secondType.getId();

        var updated = serviceRequestTypeService.updateEmergencyFlag(id, true);

        assertThat(updated.getEmergencyFlag()).isTrue();

        var updatedFirstType = serviceRequestTypeRepository.findById(firstType.getId());
        assertThat(updatedFirstType)
                .isPresent()
                .get()
                .extracting(ServiceRequestType::getEmergencyFlag)
                .isEqualTo(false);
    }

    @Test
    void updateEmergencyFlag_shouldThrowValidationException_whenEmergencyFlagIsFalse() {
        var id = firstType.getId();

        assertThatThrownBy(() -> serviceRequestTypeService.updateEmergencyFlag(id, false))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldMarkTypeAsDeleted_whenTypeIsNotEmergency() {
        var id = secondType.getId();

        serviceRequestTypeService.delete(id);

        var updated = serviceRequestTypeRepository.findById(id);

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(ServiceRequestType::getDeleted)
                .isEqualTo(true);
    }

    @Test
    void delete_shouldThrowValidationException_whenTypeIsEmergency() {
        var id = firstType.getId();

        assertThatThrownBy(() -> serviceRequestTypeService.delete(id))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ServiceRequestTypeExceptionCode.EMERGENCY_TYPE_CANNOT_BE_DELETED)
                .extracting("exceptionCode.code")
                .isEqualTo("ROOT-SRT-004");
    }
}
