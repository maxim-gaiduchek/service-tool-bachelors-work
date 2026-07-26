package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.filter.EquipmentTypeFilter;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EquipmentTypeServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private EquipmentTypeServiceImpl equipmentTypeService;

    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;

    private EquipmentType firstEquipmentType;
    private EquipmentType secondEquipmentType;
    private EquipmentType deletedEquipmentType;

    @BeforeEach
    void setUp() {
        equipmentTypeRepository.deleteAll();

        firstEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.FORKLIFT, false)
        );
        secondEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.FORKLIFT_COMPONENT, false)
        );
        deletedEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.FORKLIFT, true)
        );
    }

    @AfterEach
    void tearDown() {
        equipmentTypeRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnEquipmentType_whenEquipmentTypeExists() {
        var result = equipmentTypeService.findById(firstEquipmentType.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(EquipmentType::getId)
                .isEqualTo(firstEquipmentType.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId(),
                deletedEquipmentType.getId()
        );

        assertThatThrownBy(() -> equipmentTypeService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnOnlyNonDeletedEquipmentTypes() {
        var result = equipmentTypeService.findAll();

        assertThat(result)
                .hasSize(2)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(firstEquipmentType.getId(), secondEquipmentType.getId());

        assertThat(result)
                .extracting(EquipmentType::getDeleted)
                .containsOnly(false);
    }

    @Test
    void findAllWithFilter_shouldReturnAllMatchingEquipmentTypes_whenFilterIsEmpty() {
        var filter = EquipmentTypeFilter.builder().build();

        var result = equipmentTypeService.findAll(filter);

        assertThat(result)
                .hasSize(3)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(
                        firstEquipmentType.getId(),
                        secondEquipmentType.getId(),
                        deletedEquipmentType.getId()
                );
    }

    @Test
    void findAllWithFilter_shouldReturnOnlyNonDeletedEquipmentTypes_whenFilterIsNull() {
        var result = equipmentTypeService.findAll(null);

        assertThat(result)
                .hasSize(2)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(firstEquipmentType.getId(), secondEquipmentType.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByDeleted() {
        var filter = EquipmentTypeFilter.builder()
                .deleted(true)
                .build();

        var result = equipmentTypeService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(EquipmentType::getId)
                .containsExactly(deletedEquipmentType.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByUnitTypes() {
        var filter = EquipmentTypeFilter.builder()
                .unitTypes(List.of(UnitType.FORKLIFT_COMPONENT))
                .build();

        var result = equipmentTypeService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(EquipmentType::getId)
                .containsExactly(secondEquipmentType.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByMultipleUnitTypes() {
        var filter = EquipmentTypeFilter.builder()
                .unitTypes(List.of(UnitType.FORKLIFT, UnitType.FORKLIFT_COMPONENT))
                .build();

        var result = equipmentTypeService.findAll(filter);

        assertThat(result)
                .hasSize(3)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(
                        firstEquipmentType.getId(),
                        secondEquipmentType.getId(),
                        deletedEquipmentType.getId()
                );
    }

    @Test
    void findAllWithFilter_shouldCombineFilters() {
        var filter = EquipmentTypeFilter.builder()
                .deleted(true)
                .unitTypes(List.of(UnitType.FORKLIFT))
                .build();

        var result = equipmentTypeService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(EquipmentType::getId)
                .containsExactly(deletedEquipmentType.getId());
    }

    @Test
    void findAllByIds_shouldReturnAllFoundEquipmentTypes() {
        var result = equipmentTypeService.findAllByIds(List.of(firstEquipmentType.getId(), secondEquipmentType.getId()));

        assertThat(result)
                .hasSize(2)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(firstEquipmentType.getId(), secondEquipmentType.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoEquipmentTypesExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId(),
                deletedEquipmentType.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId(),
                deletedEquipmentType.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = equipmentTypeService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllEquipmentTypes_whenAllEquipmentTypesExist() {
        var ids = List.of(firstEquipmentType.getId(), secondEquipmentType.getId());

        var result = equipmentTypeService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(EquipmentType::getId)
                .containsExactlyInAnyOrder(firstEquipmentType.getId(), secondEquipmentType.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyEquipmentTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId(),
                deletedEquipmentType.getId()
        );
        var ids = List.of(firstEquipmentType.getId(), nonExistingId);

        assertThatThrownBy(() -> equipmentTypeService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateEquipmentType_whenNamesAndUnitTypeAreUnique() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New equipment type",
                        LanguageCode.CZ, "Novy typ zarizeni"
                )))
                .unitType(UnitType.FORKLIFT)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "New description",
                        LanguageCode.CZ, "Novy popis"
                )))
                .deleted(true)
                .build();

        var created = equipmentTypeService.create(equipmentTypeDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getNames()).isEqualTo(equipmentTypeDto.getNames());
        assertThat(created.getUnitType()).isEqualTo(equipmentTypeDto.getUnitType());
        assertThat(created.getDescriptions()).isEqualTo(equipmentTypeDto.getDescriptions());
        assertThat(created.getDeleted()).isFalse();

        var persisted = equipmentTypeRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(equipmentType -> {
                    assertThat(equipmentType.getNames()).isEqualTo(equipmentTypeDto.getNames());
                    assertThat(equipmentType.getUnitType()).isEqualTo(equipmentTypeDto.getUnitType());
                    assertThat(equipmentType.getDescriptions()).isEqualTo(equipmentTypeDto.getDescriptions());
                    assertThat(equipmentType.getDeleted()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenEnglishNameAlreadyExistsForSameUnitType() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, firstEquipmentType.getNames().get(LanguageCode.EN)
                )))
                .unitType(firstEquipmentType.getUnitType())
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .build();

        assertThatThrownBy(() -> equipmentTypeService.create(equipmentTypeDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldThrowValidationException_whenAnyLocalizedNameAlreadyExistsForSameUnitType() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.UA, "Unique UA name",
                        LanguageCode.CZ, firstEquipmentType.getNames().get(LanguageCode.CZ)
                )))
                .unitType(firstEquipmentType.getUnitType())
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .build();

        assertThatThrownBy(() -> equipmentTypeService.create(equipmentTypeDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldAllowSameLocalizedName_whenUnitTypeIsDifferent() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, firstEquipmentType.getNames().get(LanguageCode.EN)
                )))
                .unitType(UnitType.FORKLIFT_COMPONENT)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Another description"
                )))
                .build();

        var created = equipmentTypeService.create(equipmentTypeDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getNames()).isEqualTo(equipmentTypeDto.getNames());
        assertThat(created.getUnitType()).isEqualTo(UnitType.FORKLIFT_COMPONENT);
    }

    @Test
    void update_shouldUpdateNamesAndDescriptions_whenDataIsValid() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .id(firstEquipmentType.getId())
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated equipment type",
                        LanguageCode.CZ, "Aktualizovany typ zarizeni"
                )))
                .unitType(UnitType.FORKLIFT_COMPONENT)
                .descriptions(new EnumMap<>(Map.of(
                        LanguageCode.EN, "Updated description",
                        LanguageCode.CZ, "Aktualizovany popis"
                )))
                .deleted(true)
                .build();

        var updated = equipmentTypeService.update(firstEquipmentType.getId(), equipmentTypeDto);

        assertThat(updated.getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(updated.getNames()).isEqualTo(equipmentTypeDto.getNames());
        assertThat(updated.getDescriptions()).isEqualTo(equipmentTypeDto.getDescriptions());

        assertThat(updated.getUnitType()).isEqualTo(firstEquipmentType.getUnitType());
        assertThat(updated.getDeleted()).isEqualTo(firstEquipmentType.getDeleted());

        var persisted = equipmentTypeRepository.findById(firstEquipmentType.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(equipmentType -> {
                    assertThat(equipmentType.getId()).isEqualTo(firstEquipmentType.getId());
                    assertThat(equipmentType.getNames()).isEqualTo(equipmentTypeDto.getNames());
                    assertThat(equipmentType.getDescriptions()).isEqualTo(equipmentTypeDto.getDescriptions());
                    assertThat(equipmentType.getUnitType()).isEqualTo(firstEquipmentType.getUnitType());
                    assertThat(equipmentType.getDeleted()).isEqualTo(firstEquipmentType.getDeleted());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenEquipmentTypeDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId(),
                deletedEquipmentType.getId()
        );
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .id(nonExistingId)
                .names(new EnumMap<>(Map.of(LanguageCode.EN, "Updated equipment type")))
                .unitType(UnitType.FORKLIFT)
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        assertThatThrownBy(() -> equipmentTypeService.update(nonExistingId, equipmentTypeDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenAnyLocalizedNameAlreadyExistsForSameUnitTypeAndAnotherEquipmentType() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .id(firstEquipmentType.getId())
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, secondEquipmentType.getNames().get(LanguageCode.EN)
                )))
                .unitType(secondEquipmentType.getUnitType())
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();
        var id = firstEquipmentType.getId();

        assertThatThrownBy(() -> equipmentTypeService.update(id, equipmentTypeDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldAllowSameLocalizedName_whenUnitTypeIsDifferentForAnotherEquipmentType() {
        var equipmentTypeDto = EquipmentTypeDto.builder()
                .id(firstEquipmentType.getId())
                .names(new EnumMap<>(Map.of(
                        LanguageCode.EN, secondEquipmentType.getNames().get(LanguageCode.EN)
                )))
                .unitType(UnitType.FORKLIFT)
                .descriptions(new EnumMap<>(Map.of(LanguageCode.EN, "Updated description")))
                .build();

        var updated = equipmentTypeService.update(firstEquipmentType.getId(), equipmentTypeDto);

        assertThat(updated.getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(updated.getNames()).isEqualTo(equipmentTypeDto.getNames());
        assertThat(updated.getUnitType()).isEqualTo(firstEquipmentType.getUnitType());
    }

    @Test
    void saveAll_shouldSaveAllEquipmentTypes() {
        var equipmentTypes = List.of(
                createTestEquipmentType(
                        new EnumMap<>(Map.of(LanguageCode.EN, "Bulk 1")),
                        UnitType.FORKLIFT,
                        new EnumMap<>(Map.of(LanguageCode.EN, "Bulk description 1")),
                        false
                ),
                createTestEquipmentType(
                        new EnumMap<>(Map.of(LanguageCode.EN, "Bulk 2")),
                        UnitType.FORKLIFT_COMPONENT,
                        new EnumMap<>(Map.of(LanguageCode.EN, "Bulk description 2")),
                        false
                )
        );

        var saved = equipmentTypeService.saveAll(equipmentTypes);

        assertThat(saved).hasSize(2);
        assertThat(saved)
                .extracting(EquipmentType::getId)
                .doesNotContainNull();
    }

    @Test
    void delete_shouldMarkEquipmentTypeAsDeleted() {
        equipmentTypeService.delete(firstEquipmentType.getId());

        var updated = equipmentTypeRepository.findById(firstEquipmentType.getId());

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(EquipmentType::getDeleted)
                .isEqualTo(true);
    }
}
