package ust.servicetool.service.root.domain.general.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.filter.ManufacturerFilter;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;

class ManufacturerServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ManufacturerServiceImpl manufacturerService;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    private Manufacturer firstManufacturer;
    private Manufacturer secondManufacturer;
    private Manufacturer deletedManufacturer;

    @BeforeEach
    void setUp() {
        manufacturerRepository.deleteAll();

        firstManufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.FORKLIFT, false)
        );
        secondManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.FORKLIFT_COMPONENT, false)
        );
        deletedManufacturer = manufacturerRepository.save(
                createTestManufacturer(3, UnitType.FORKLIFT, true)
        );
    }

    @AfterEach
    void tearDown() {
        manufacturerRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnManufacturer_whenManufacturerExists() {
        var result = manufacturerService.findById(firstManufacturer.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Manufacturer::getId)
                .isEqualTo(firstManufacturer.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenManufacturerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId(),
                deletedManufacturer.getId()
        );

        assertThatThrownBy(() -> manufacturerService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnOnlyNonDeletedManufacturers() {
        var result = manufacturerService.findAll();

        assertThat(result)
                .hasSize(2)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(firstManufacturer.getId(), secondManufacturer.getId());

        assertThat(result)
                .extracting(Manufacturer::getDeleted)
                .containsOnly(false);
    }

    @Test
    void findAllWithFilter_shouldReturnAllMatchingManufacturers_whenFilterIsEmpty() {
        var filter = ManufacturerFilter.builder().build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(3)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(
                        firstManufacturer.getId(),
                        secondManufacturer.getId(),
                        deletedManufacturer.getId()
                );
    }

    @Test
    void findAllWithFilter_shouldReturnOnlyNonDeletedManufacturers_whenFilterIsNull() {
        var result = manufacturerService.findAll(null);

        assertThat(result)
                .hasSize(2)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(firstManufacturer.getId(), secondManufacturer.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByName() {
        var filter = ManufacturerFilter.builder()
                .name("1")
                .build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(Manufacturer::getId)
                .containsExactly(firstManufacturer.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByDeleted() {
        var filter = ManufacturerFilter.builder()
                .deleted(true)
                .build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(Manufacturer::getId)
                .containsExactly(deletedManufacturer.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByUnitTypes() {
        var filter = ManufacturerFilter.builder()
                .unitTypes(List.of(UnitType.FORKLIFT_COMPONENT))
                .build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(Manufacturer::getId)
                .containsExactly(secondManufacturer.getId());
    }

    @Test
    void findAllWithFilter_shouldFilterByMultipleUnitTypes() {
        var filter = ManufacturerFilter.builder()
                .unitTypes(List.of(UnitType.FORKLIFT, UnitType.FORKLIFT_COMPONENT))
                .build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(3)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(
                        firstManufacturer.getId(),
                        secondManufacturer.getId(),
                        deletedManufacturer.getId()
                );
    }

    @Test
    void findAllWithFilter_shouldCombineFilters() {
        var filter = ManufacturerFilter.builder()
                .name("3")
                .deleted(true)
                .unitTypes(List.of(UnitType.FORKLIFT))
                .build();

        var result = manufacturerService.findAll(filter);

        assertThat(result)
                .hasSize(1)
                .extracting(Manufacturer::getId)
                .containsExactly(deletedManufacturer.getId());
    }

    @Test
    void findAllByIds_shouldReturnAllFoundManufacturers() {
        var result = manufacturerService.findAllByIds(List.of(firstManufacturer.getId(), secondManufacturer.getId()));

        assertThat(result)
                .hasSize(2)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(firstManufacturer.getId(), secondManufacturer.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoManufacturersExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId(),
                deletedManufacturer.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId(),
                deletedManufacturer.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = manufacturerService.findAllByIds(ids);

        assertThat(result).isEmpty();
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllManufacturers_whenAllManufacturersExist() {
        var ids = List.of(firstManufacturer.getId(), secondManufacturer.getId());

        var result = manufacturerService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Manufacturer::getId)
                .containsExactlyInAnyOrder(firstManufacturer.getId(), secondManufacturer.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenAnyManufacturerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId(),
                deletedManufacturer.getId()
        );
        var ids = List.of(firstManufacturer.getId(), nonExistingId);

        assertThatThrownBy(() -> manufacturerService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateManufacturer_whenNameAndUnitTypeAreUnique() {
        var manufacturerDto = ManufacturerDto.builder()
                .name("New manufacturer")
                .unitType(UnitType.FORKLIFT)
                .description("New description")
                .deleted(true)
                .build();

        var created = manufacturerService.create(manufacturerDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(manufacturerDto.getName());
        assertThat(created.getUnitType()).isEqualTo(manufacturerDto.getUnitType());
        assertThat(created.getDescription()).isEqualTo(manufacturerDto.getDescription());
        assertThat(created.getDeleted()).isFalse();

        var persisted = manufacturerRepository.findById(created.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(manufacturer -> {
                    assertThat(manufacturer.getName()).isEqualTo(manufacturerDto.getName());
                    assertThat(manufacturer.getUnitType()).isEqualTo(manufacturerDto.getUnitType());
                    assertThat(manufacturer.getDescription()).isEqualTo(manufacturerDto.getDescription());
                    assertThat(manufacturer.getDeleted()).isFalse();
                });
    }

    @Test
    void create_shouldThrowValidationException_whenNameAlreadyExistsForSameUnitType() {
        var manufacturerDto = ManufacturerDto.builder()
                .name(firstManufacturer.getName())
                .unitType(firstManufacturer.getUnitType())
                .description("Another description")
                .build();

        assertThatThrownBy(() -> manufacturerService.create(manufacturerDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void create_shouldAllowSameName_whenUnitTypeIsDifferent() {
        var manufacturerDto = ManufacturerDto.builder()
                .name(firstManufacturer.getName())
                .unitType(UnitType.FORKLIFT_COMPONENT)
                .description("Another description")
                .build();

        var created = manufacturerService.create(manufacturerDto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo(firstManufacturer.getName());
        assertThat(created.getUnitType()).isEqualTo(UnitType.FORKLIFT_COMPONENT);
    }

    @Test
    void update_shouldUpdateManufacturer_whenDataIsValid() {
        var manufacturerDto = ManufacturerDto.builder()
                .id(firstManufacturer.getId())
                .name("Updated manufacturer name")
                .unitType(UnitType.FORKLIFT_COMPONENT)
                .description("Updated manufacturer description")
                .deleted(true)
                .build();

        var updated = manufacturerService.update(firstManufacturer.getId(), manufacturerDto);

        assertThat(updated.getId()).isEqualTo(firstManufacturer.getId());
        assertThat(updated.getName()).isEqualTo(manufacturerDto.getName());
        assertThat(updated.getUnitType()).isEqualTo(firstManufacturer.getUnitType());
        assertThat(updated.getDescription()).isEqualTo(manufacturerDto.getDescription());
        assertThat(updated.getDeleted()).isEqualTo(firstManufacturer.getDeleted());

        var persisted = manufacturerRepository.findById(firstManufacturer.getId());

        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(manufacturer -> {
                    assertThat(manufacturer.getId()).isEqualTo(firstManufacturer.getId());
                    assertThat(manufacturer.getName()).isEqualTo(manufacturerDto.getName());
                    assertThat(manufacturer.getUnitType()).isEqualTo(firstManufacturer.getUnitType());
                    assertThat(manufacturer.getDescription()).isEqualTo(manufacturerDto.getDescription());
                    assertThat(manufacturer.getDeleted()).isEqualTo(firstManufacturer.getDeleted());
                });
    }

    @Test
    void update_shouldThrowEntityNotFoundException_whenManufacturerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId(),
                deletedManufacturer.getId()
        );

        var manufacturerDto = ManufacturerDto.builder()
                .id(nonExistingId)
                .name("Updated manufacturer name")
                .unitType(UnitType.FORKLIFT)
                .description("Updated manufacturer description")
                .build();

        assertThatThrownBy(() -> manufacturerService.update(nonExistingId, manufacturerDto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowValidationException_whenNameAlreadyExistsForSameUnitTypeAndAnotherManufacturer() {
        var manufacturerDto = ManufacturerDto.builder()
                .id(firstManufacturer.getId())
                .name(secondManufacturer.getName())
                .unitType(secondManufacturer.getUnitType())
                .description("Updated manufacturer description")
                .build();
        var id = firstManufacturer.getId();

        assertThatThrownBy(() -> manufacturerService.update(id, manufacturerDto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldAllowSameName_whenUnitTypeIsDifferentForAnotherManufacturer() {
        var manufacturerDto = ManufacturerDto.builder()
                .id(firstManufacturer.getId())
                .name(secondManufacturer.getName())
                .unitType(UnitType.FORKLIFT)
                .description("Updated manufacturer description")
                .build();

        var updated = manufacturerService.update(firstManufacturer.getId(), manufacturerDto);

        assertThat(updated.getId()).isEqualTo(firstManufacturer.getId());
        assertThat(updated.getName()).isEqualTo(secondManufacturer.getName());
        assertThat(updated.getUnitType()).isEqualTo(UnitType.FORKLIFT);
    }

    @Test
    void delete_shouldMarkManufacturerAsDeleted() {
        manufacturerService.delete(firstManufacturer.getId());

        var updated = manufacturerRepository.findById(firstManufacturer.getId());

        assertThat(updated)
                .isPresent()
                .get()
                .extracting(Manufacturer::getDeleted)
                .isEqualTo(true);
    }
}
