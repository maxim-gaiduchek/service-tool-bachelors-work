package ust.servicetool.service.root.domain.unit.component.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
import ust.servicetool.service.root.domain.unit.component.filter.ForkliftComponentFilter;
import ust.servicetool.service.root.domain.unit.component.repository.ForkliftComponentRepository;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.repository.ForkliftRepository;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.component.datafactory.ForkliftComponentTestData.createTestForkliftComponent;
import static ust.servicetool.service.root.domain.unit.forklift.datafactory.ForkliftTestData.createTestForklift;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ForkliftComponentServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ForkliftComponentServiceImpl forkliftComponentService;

    @Autowired
    private ForkliftComponentRepository forkliftComponentRepository;
    @Autowired
    private ForkliftRepository forkliftRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    @MockitoBean
    private HistoryService historyService;

    private Manufacturer firstManufacturer;
    private Manufacturer secondManufacturer;

    private EquipmentType firstEquipmentType;
    private EquipmentType secondEquipmentType;

    private Forklift firstForklift;
    private Forklift secondForklift;

    private ForkliftComponent firstForkliftComponent;
    private ForkliftComponent secondForkliftComponent;

    private Worker adminWorker;

    private Location firstLocation;
    private Location secondLocation;

    @BeforeEach
    void setUp() {
        contractRepository.deleteAll();
        forkliftComponentRepository.deleteAll();
        forkliftRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();

        var firstRegion = regionRepository.save(createTestRegion(1, false));
        var secondRegion = regionRepository.save(createTestRegion(2, false));

        var firstCompany = companyRepository.save(createTestCompany(1, false));

        firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );

        secondLocation = locationRepository.save(
                createTestLocation(2, false, secondRegion, firstCompany)
        );

        firstManufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.FORKLIFT_COMPONENT, false)
        );
        secondManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.FORKLIFT_COMPONENT, false)
        );

        firstEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.FORKLIFT_COMPONENT, false)
        );
        secondEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.FORKLIFT_COMPONENT, false)
        );

        var forkliftManufacturer = manufacturerRepository.save(
                createTestManufacturer(3, UnitType.FORKLIFT, false)
        );
        var forkliftEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.FORKLIFT, false)
        );

        firstForklift = forkliftRepository.save(
                createTestForklift(
                        1,
                        forkliftManufacturer,
                        forkliftEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondForklift = forkliftRepository.save(
                createTestForklift(
                        2,
                        forkliftManufacturer,
                        forkliftEquipmentType,
                        secondLocation,
                        false
                )
        );

        firstForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        1,
                        firstManufacturer,
                        firstEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        2,
                        secondManufacturer,
                        secondEquipmentType,
                        secondLocation,
                        false
                )
        );

        firstForklift.getComponents().clear();
        firstForklift.getComponents().add(firstForkliftComponent);

        secondForklift.getComponents().clear();
        secondForklift.getComponents().add(secondForkliftComponent);

        firstForklift = forkliftRepository.save(firstForklift);
        secondForklift = forkliftRepository.save(secondForklift);

        adminWorker = createTestWorker(1, new ArrayList<>(List.of(firstRegion)));
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        entityManager.flush();
        entityManager.clear();

        firstForklift = forkliftRepository.findById(firstForklift.getId()).orElseThrow();
        secondForklift = forkliftRepository.findById(secondForklift.getId()).orElseThrow();
        firstForkliftComponent = forkliftComponentRepository.findById(firstForkliftComponent.getId()).orElseThrow();
        secondForkliftComponent = forkliftComponentRepository.findById(secondForkliftComponent.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        contractRepository.save(
                createTestContract(
                        1,
                        UnitOwnershipType.SALE,
                        LocalDate.now().minusDays(20),
                        null,
                        firstCompany
                )
        );

        entityManager.flush();
        entityManager.clear();

        firstForklift = forkliftRepository.findById(firstForklift.getId()).orElseThrow();
        secondForklift = forkliftRepository.findById(secondForklift.getId()).orElseThrow();
        firstForkliftComponent = forkliftComponentRepository.findById(firstForkliftComponent.getId()).orElseThrow();
        secondForkliftComponent = forkliftComponentRepository.findById(secondForkliftComponent.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        reset(historyService, authorizedUserService);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
    }

    @AfterEach
    void tearDown() {
        entityManager.clear();

        contractRepository.deleteAll();
        forkliftComponentRepository.deleteAll();
        forkliftRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnForkliftComponent_whenEntityExists() {
        var result = forkliftComponentService.findById(firstForkliftComponent.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ForkliftComponent::getId)
                .isEqualTo(firstForkliftComponent.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForkliftComponent.getId(),
                secondForkliftComponent.getId()
        );

        assertThatThrownBy(() -> forkliftComponentService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllEntities_whenAllIdsExist() {
        var ids = List.of(firstForkliftComponent.getId(), secondForkliftComponent.getId());

        var result = forkliftComponentService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ForkliftComponent::getId)
                .containsExactlyInAnyOrder(firstForkliftComponent.getId(), secondForkliftComponent.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenSomeIdDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForkliftComponent.getId(),
                secondForkliftComponent.getId()
        );
        var ids = List.of(firstForkliftComponent.getId(), nonExistingId);

        assertThatThrownBy(() -> forkliftComponentService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllForkliftComponents_whenFilterIsEmpty() {
        var filter = ForkliftComponentFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        ForkliftComponentSearchResultDto result = forkliftComponentService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getForkliftComponents()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterBySerialNumber() {
        var filter = ForkliftComponentFilter.builder()
                .serialNumber("COMPONENT-SERIAL")
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getForkliftComponents())
                .hasSize(2)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(secondForkliftComponent.getId(), firstForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByModel() {
        var filter = ForkliftComponentFilter.builder()
                .model("COMPONENT-MODEL-2")
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(secondForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMin() {
        var filter = ForkliftComponentFilter.builder()
                .yearOfProductionMin(secondForkliftComponent.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(secondForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMax() {
        var filter = ForkliftComponentFilter.builder()
                .yearOfProductionMax(firstForkliftComponent.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(firstForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByManufacturerIds() {
        var filter = ForkliftComponentFilter.builder()
                .manufacturerIds(List.of(firstManufacturer.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(firstForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByEquipmentTypeIds() {
        var filter = ForkliftComponentFilter.builder()
                .equipmentTypeIds(List.of(secondEquipmentType.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(secondForkliftComponent.getId());
    }

    @Test
    void findAll_shouldFilterByForkliftIds() {
        var filter = ForkliftComponentFilter.builder()
                .forkliftIds(List.of(firstForklift.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftComponentService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForkliftComponents())
                .hasSize(1)
                .extracting(ForkliftComponentDto::getId)
                .containsExactly(firstForkliftComponent.getId());
    }

    @Test
    void create_shouldCreateForkliftComponent_andWriteHistory() {
        var dto = ForkliftComponentDto.builder()
                .serialNumber("NEW-COMPONENT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New component")
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var created = forkliftComponentService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(created.getManufacturer().getId()).isEqualTo(firstManufacturer.getId());
        assertThat(created.getEquipmentType().getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(created.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(HistoryAction.CREATE_FORKLIFT_COMPONENT));
    }

    @Test
    void create_shouldThrowException_whenManufacturerDoesNotExist() {
        var nonExistingManufacturerId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId()
        );

        var dto = ForkliftComponentDto.builder()
                .serialNumber("NEW-COMPONENT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New component")
                .manufacturer(ManufacturerDto.builder().id(nonExistingManufacturerId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftComponentService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var dto = ForkliftComponentDto.builder()
                .serialNumber("NEW-COMPONENT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New component")
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftComponentService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateForkliftComponent_andWriteHistory() {
        var id = firstForkliftComponent.getId();

        var dto = ForkliftComponentDto.builder()
                .id(id)
                .serialNumber("UPDATED-COMPONENT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated component")
                .manufacturer(ManufacturerDto.builder().id(secondManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(secondLocation.getId()).build())
                .build();

        var updated = forkliftComponentService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(updated.getModel()).isEqualTo(dto.getModel());
        assertThat(updated.getYearOfProduction()).isEqualTo(dto.getYearOfProduction());
        assertThat(updated.getDescription()).isEqualTo(dto.getDescription());
        assertThat(updated.getManufacturer().getId()).isEqualTo(secondManufacturer.getId());
        assertThat(updated.getEquipmentType().getId()).isEqualTo(secondEquipmentType.getId());
        assertThat(updated.getLocation().getId()).isEqualTo(secondLocation.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(HistoryAction.UPDATE_FORKLIFT_COMPONENT));
    }

    @Test
    void update_shouldThrowException_whenManufacturerDoesNotExist() {
        var nonExistingManufacturerId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId()
        );

        var id = firstForkliftComponent.getId();

        var dto = ForkliftComponentDto.builder()
                .id(id)
                .serialNumber("UPDATED-COMPONENT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated component")
                .manufacturer(ManufacturerDto.builder().id(nonExistingManufacturerId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftComponentService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var id = firstForkliftComponent.getId();

        var dto = ForkliftComponentDto.builder()
                .id(id)
                .serialNumber("UPDATED-COMPONENT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated component")
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftComponentService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_shouldSoftDeleteForkliftComponent_andWriteHistory() {
        var id = firstForkliftComponent.getId();

        forkliftComponentService.delete(id);

        var deleted = forkliftComponentRepository.findById(id);

        assertThat(deleted)
                .isPresent()
                .get()
                .satisfies(component -> assertThat(component.getDeleted()).isTrue());

        verify(historyService).createHistoryForDeletedEntity(any(), any(), eq(id),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(HistoryAction.DELETE_FORKLIFT_COMPONENT));
    }

    @Test
    void delete_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForkliftComponent.getId(),
                secondForkliftComponent.getId()
        );

        assertThatThrownBy(() -> forkliftComponentService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
