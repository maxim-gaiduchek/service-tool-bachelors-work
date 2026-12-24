package ust.servicetool.service.root.domain.unit.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.repository.UnitRepository;
import ust.servicetool.service.root.domain.unit.service.UnitService;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.unit.datafactory.UnitTestData.createTestUnit;

@Disabled
class UnitServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private UnitService unitService;

    @Autowired
    private UnitRepository unitRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;

    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;

    private Manufacturer manufacturer;
    private Model model;
    private EquipmentType equipmentType;

    private Unit firstUnit;
    private Unit secondUnit;
    private Unit deletedUnit;

    @BeforeEach
    void setUp() {
        unitRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();

        manufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.TRUCK, false)
        );
        model = modelRepository.save(createTestModel(1, manufacturer, false));

        equipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(
                        Map.of(
                                LanguageCode.EN, "TEST EQUIPMENT TYPE 1",
                                LanguageCode.CZ, "TESTOVACI TYP ZARIZENI 1"
                        ),
                        UnitType.TRUCK,
                        Map.of(
                                LanguageCode.EN, "Test equipment type description 1",
                                LanguageCode.CZ, "Testovaci popis typu zarizeni 1"
                        ),
                        false
                )
        );

        firstUnit = unitRepository.save(
                createTestUnit(1, UnitType.TRUCK, model, equipmentType, false)
        );
        secondUnit = unitRepository.save(
                createTestUnit(2, UnitType.TRUCK, model, equipmentType, false)
        );
        deletedUnit = unitRepository.save(
                createTestUnit(3, UnitType.TRUCK, model, equipmentType, true)
        );
    }

    @Test
    void findById_shouldReturnUnit_whenUnitExists() {
        var result = unitService.findById(firstUnit.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Unit::getId)
                .isEqualTo(firstUnit.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenUnitDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUnit.getId(),
                secondUnit.getId(),
                deletedUnit.getId()
        );

        assertThatThrownBy(() -> unitService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAllByIds_shouldReturnAllFoundUnits() {
        var ids = List.of(firstUnit.getId(), secondUnit.getId());

        var result = unitService.findAllByIds(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Unit::getId)
                .containsExactlyInAnyOrder(firstUnit.getId(), secondUnit.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoUnitsExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUnit.getId(),
                secondUnit.getId(),
                deletedUnit.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUnit.getId(),
                secondUnit.getId(),
                deletedUnit.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = unitService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllUnits_whenAllUnitsExist() {
        var ids = List.of(firstUnit.getId(), secondUnit.getId());

        var result = unitService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Unit::getId)
                .containsExactlyInAnyOrder(firstUnit.getId(), secondUnit.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyUnitDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUnit.getId(),
                secondUnit.getId(),
                deletedUnit.getId()
        );
        var ids = List.of(firstUnit.getId(), nonExistingId);

        assertThatThrownBy(() -> unitService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void save_shouldPersistUnit() {
        var unitToSave = createTestUnit(10, UnitType.ATTACHMENT, model, equipmentType, false);

        var saved = unitService.save(unitToSave);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSerialNumber()).isEqualTo(unitToSave.getSerialNumber());
        assertThat(saved.getModel().getId()).isEqualTo(unitToSave.getModel().getId());
        assertThat(saved.getType()).isEqualTo(unitToSave.getType());
        assertThat(saved.getYearOfProduction()).isEqualTo(unitToSave.getYearOfProduction());
        assertThat(saved.getDescription()).isEqualTo(unitToSave.getDescription());
        assertThat(saved.getDeleted()).isEqualTo(unitToSave.getDeleted());
        assertThat(saved.getManufacturer()).isNotNull();
        assertThat(saved.getManufacturer().getId()).isEqualTo(manufacturer.getId());
        assertThat(saved.getEquipmentType()).isNotNull();
        assertThat(saved.getEquipmentType().getId()).isEqualTo(equipmentType.getId());

        var persisted = unitRepository.findById(saved.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(unit -> {
                    assertThat(unit.getSerialNumber()).isEqualTo(unitToSave.getSerialNumber());
                    assertThat(unit.getModel().getId()).isEqualTo(unitToSave.getModel().getId());
                    assertThat(unit.getType()).isEqualTo(unitToSave.getType());
                    assertThat(unit.getYearOfProduction()).isEqualTo(unitToSave.getYearOfProduction());
                    assertThat(unit.getDescription()).isEqualTo(unitToSave.getDescription());
                    assertThat(unit.getDeleted()).isEqualTo(unitToSave.getDeleted());
                    assertThat(unit.getManufacturer()).isNotNull();
                    assertThat(unit.getManufacturer().getId()).isEqualTo(manufacturer.getId());
                    assertThat(unit.getEquipmentType()).isNotNull();
                    assertThat(unit.getEquipmentType().getId()).isEqualTo(equipmentType.getId());
                });
    }

    @Test
    void checkSerialNumberExistence_shouldThrowValidationException_whenSerialNumberAlreadyExists() {
        var serialNumber = firstUnit.getSerialNumber();

        assertThatThrownBy(() -> unitService.checkSerialNumberExistence(serialNumber))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void checkSerialNumberExistence_shouldNotThrow_whenSerialNumberDoesNotExist() {
        var serialNumber = "UNIQUE-SERIAL-NUMBER";

        unitService.checkSerialNumberExistence(serialNumber);

        assertThat(Boolean.TRUE).isTrue();
    }

    @Test
    void checkSerialNumberExistenceWithExcludeId_shouldThrowValidationException_whenSerialNumberExistsForAnotherUnit() {
        var serialNumber = secondUnit.getSerialNumber();
        var excludeId = firstUnit.getId();

        assertThatThrownBy(() -> unitService.checkSerialNumberExistence(serialNumber, excludeId))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void checkSerialNumberExistenceWithExcludeId_shouldNotThrow_whenSerialNumberBelongsToExcludedUnit() {
        var serialNumber = firstUnit.getSerialNumber();
        var excludeId = firstUnit.getId();

        unitService.checkSerialNumberExistence(serialNumber, excludeId);

        assertThat(Boolean.TRUE).isTrue();
    }
}
