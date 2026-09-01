package ust.servicetool.service.root.domain.unit.forklift.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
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
import ust.servicetool.service.root.domain.unit.component.repository.ForkliftComponentRepository;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftFullInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import ust.servicetool.service.root.domain.unit.forklift.filter.ForkliftFilter;
import ust.servicetool.service.root.domain.unit.forklift.repository.ForkliftRepository;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.math.BigDecimal;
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

class ForkliftServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ForkliftServiceImpl forkliftService;

    @Autowired
    private ForkliftRepository forkliftRepository;
    @Autowired
    private ForkliftComponentRepository forkliftComponentRepository;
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
    private ForkliftComponent thirdForkliftComponent;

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
                createTestManufacturer(1, UnitType.FORKLIFT, false)
        );
        secondManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.FORKLIFT, false)
        );

        firstEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.FORKLIFT, false)
        );
        secondEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.FORKLIFT, false)
        );

        var componentManufacturer = manufacturerRepository.save(
                createTestManufacturer(3, UnitType.FORKLIFT_COMPONENT, false)
        );
        var componentEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.FORKLIFT_COMPONENT, false)
        );

        firstForklift = createTestForklift(
                1,
                firstManufacturer,
                firstEquipmentType,
                firstLocation,
                false
        );
        firstForklift.setOperatingHours(BigDecimal.valueOf(100));
        firstForklift = forkliftRepository.save(firstForklift);

        secondForklift = createTestForklift(
                2,
                secondManufacturer,
                secondEquipmentType,
                secondLocation,
                false
        );
        secondForklift.setOperatingHours(BigDecimal.valueOf(200));
        secondForklift = forkliftRepository.save(secondForklift);

        firstForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        1,
                        componentManufacturer,
                        componentEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        2,
                        componentManufacturer,
                        componentEquipmentType,
                        secondLocation,
                        false
                )
        );

        thirdForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        3,
                        componentManufacturer,
                        componentEquipmentType,
                        firstLocation,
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
        thirdForkliftComponent = forkliftComponentRepository.findById(thirdForkliftComponent.getId()).orElseThrow();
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
        thirdForkliftComponent = forkliftComponentRepository.findById(thirdForkliftComponent.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        reset(historyService, authorizedUserService);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
    }

    @AfterEach
    void tearDown() {
        entityManager.clear();

        entityManager.flush();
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
    void findById_shouldReturnForklift_whenEntityExists() {
        var result = forkliftService.findById(firstForklift.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Forklift::getId)
                .isEqualTo(firstForklift.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForklift.getId(),
                secondForklift.getId()
        );

        assertThatThrownBy(() -> forkliftService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllEntities_whenAllIdsExist() {
        var ids = List.of(firstForklift.getId(), secondForklift.getId());

        var result = forkliftService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Forklift::getId)
                .containsExactlyInAnyOrder(firstForklift.getId(), secondForklift.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenSomeIdDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForklift.getId(),
                secondForklift.getId()
        );
        var ids = List.of(firstForklift.getId(), nonExistingId);

        assertThatThrownBy(() -> forkliftService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllForklifts_whenFilterIsEmpty() {
        var filter = ForkliftFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        ForkliftSearchResultDto result = forkliftService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getForklifts()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterBySerialNumber() {
        var filter = ForkliftFilter.builder()
                .serialNumber("FORKLIFT-SERIAL")
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getForklifts())
                .hasSize(2)
                .extracting(ForkliftDto::getId)
                .containsExactly(secondForklift.getId(), firstForklift.getId());
    }

    @Test
    void findAll_shouldFilterByModel() {
        var filter = ForkliftFilter.builder()
                .model("FORKLIFT-MODEL-2")
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(secondForklift.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMin() {
        var filter = ForkliftFilter.builder()
                .yearOfProductionMin(secondForklift.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(secondForklift.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMax() {
        var filter = ForkliftFilter.builder()
                .yearOfProductionMax(firstForklift.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(firstForklift.getId());
    }

    @Test
    void findAll_shouldFilterByManufacturerIds() {
        var filter = ForkliftFilter.builder()
                .manufacturerIds(List.of(firstManufacturer.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(firstForklift.getId());
    }

    @Test
    void findAll_shouldFilterByEquipmentTypeIds() {
        var filter = ForkliftFilter.builder()
                .equipmentTypeIds(List.of(secondEquipmentType.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(secondForklift.getId());
    }

    @Test
    void findAll_shouldFilterByOperatingHoursMin() {
        var filter = ForkliftFilter.builder()
                .operatingHoursMin(BigDecimal.valueOf(150))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(secondForklift.getId());
    }

    @Test
    void findAll_shouldFilterByOperatingHoursMax() {
        var filter = ForkliftFilter.builder()
                .operatingHoursMax(BigDecimal.valueOf(100))
                .page(1)
                .pageSize(20)
                .build();

        var result = forkliftService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getForklifts())
                .hasSize(1)
                .extracting(ForkliftDto::getId)
                .containsExactly(firstForklift.getId());
    }

    @Test
    void create_shouldCreateForklift_andWriteHistory() {
        var dto = ForkliftDto.builder()
                .serialNumber("NEW-FORKLIFT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New forklift")
                .operatingHours(BigDecimal.valueOf(123.45))
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var created = forkliftService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(created.getOperatingHours()).isEqualByComparingTo(dto.getOperatingHours());
        assertThat(created.getManufacturer().getId()).isEqualTo(firstManufacturer.getId());
        assertThat(created.getEquipmentType().getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(created.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.CREATE_FORKLIFT));
    }

    @Test
    void create_shouldThrowException_whenManufacturerDoesNotExist() {
        var nonExistingManufacturerId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId()
        );

        var dto = ForkliftDto.builder()
                .serialNumber("NEW-FORKLIFT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New forklift")
                .operatingHours(BigDecimal.valueOf(123.45))
                .manufacturer(ManufacturerDto.builder().id(nonExistingManufacturerId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var dto = ForkliftDto.builder()
                .serialNumber("NEW-FORKLIFT-1")
                .model("NEW-MODEL-1")
                .yearOfProduction(2025)
                .description("New forklift")
                .operatingHours(BigDecimal.valueOf(123.45))
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateForklift_andWriteHistory() {
        var id = firstForklift.getId();
        var dto = ForkliftDto.builder()
                .id(id)
                .serialNumber("UPDATED-FORKLIFT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated forklift")
                .operatingHours(BigDecimal.valueOf(999.99))
                .manufacturer(ManufacturerDto.builder().id(secondManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var updated = forkliftService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(updated.getModel()).isEqualTo(dto.getModel());
        assertThat(updated.getYearOfProduction()).isEqualTo(dto.getYearOfProduction());
        assertThat(updated.getDescription()).isEqualTo(dto.getDescription());
        assertThat(updated.getOperatingHours()).isEqualByComparingTo(dto.getOperatingHours());
        assertThat(updated.getManufacturer().getId()).isEqualTo(secondManufacturer.getId());
        assertThat(updated.getEquipmentType().getId()).isEqualTo(secondEquipmentType.getId());
        assertThat(updated.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.UPDATE_FORKLIFT));
    }

    @Test
    void update_shouldThrowException_whenManufacturerDoesNotExist() {
        var nonExistingManufacturerId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstManufacturer.getId(),
                secondManufacturer.getId()
        );

        var id = firstForklift.getId();
        var dto = ForkliftDto.builder()
                .id(id)
                .serialNumber("UPDATED-FORKLIFT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated forklift")
                .operatingHours(BigDecimal.valueOf(999.99))
                .manufacturer(ManufacturerDto.builder().id(nonExistingManufacturerId).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var id = firstForklift.getId();
        var dto = ForkliftDto.builder()
                .id(id)
                .serialNumber("UPDATED-FORKLIFT-1")
                .model("UPDATED-MODEL-1")
                .yearOfProduction(2030)
                .description("Updated forklift")
                .operatingHours(BigDecimal.valueOf(999.99))
                .manufacturer(ManufacturerDto.builder().id(firstManufacturer.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> forkliftService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void attachComponents_shouldDetachOldAndAttachNewComponent_andWriteHistory() {
        var id = firstForklift.getId();
        var dto = ForkliftFullInfoDto.builder()
                .id(id)
                .components(new ArrayList<>(List.of(
                        ForkliftComponentDto.builder().id(thirdForkliftComponent.getId()).build()
                )))
                .build();

        var updated = forkliftService.attachComponents(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getComponents())
                .extracting(ForkliftComponent::getId)
                .containsExactly(thirdForkliftComponent.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.ATTACH_COMPONENTS_TO_FORKLIFT));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(id), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.DETACH_COMPONENT_FROM_FORKLIFT));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(thirdForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(id), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.ATTACH_COMPONENT_TO_FORKLIFT));
    }

    @Test
    void attachComponents_shouldThrowException_whenComponentDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForkliftComponent.getId(),
                secondForkliftComponent.getId(),
                thirdForkliftComponent.getId()
        );

        var id = firstForklift.getId();
        var dto = ForkliftFullInfoDto.builder()
                .id(id)
                .components(new ArrayList<>(List.of(
                        ForkliftComponentDto.builder().id(nonExistingId).build()
                )))
                .build();

        assertThatThrownBy(() -> forkliftService.attachComponents(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void attachComponents_shouldThrowValidationException_whenComponentAlreadyUsedByAnotherForklift() {
        var id = firstForklift.getId();
        var dto = ForkliftFullInfoDto.builder()
                .id(id)
                .components(new ArrayList<>(List.of(
                        ForkliftComponentDto.builder().id(secondForkliftComponent.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> forkliftService.attachComponents(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldSoftDeleteForklift_andWriteHistory() {
        var id = firstForklift.getId();

        forkliftService.delete(id);

        var deleted = forkliftRepository.findById(id);

        assertThat(deleted)
                .isPresent()
                .get()
                .satisfies(forklift -> assertThat(forklift.getDeleted()).isTrue());

        verify(historyService).createHistoryForDeletedEntity(any(), any(), eq(id), eq(HistoryEntityType.FORKLIFT),
                eq(HistoryAction.DELETE_FORKLIFT));
    }

    @Test
    void delete_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstForklift.getId(),
                secondForklift.getId()
        );

        assertThatThrownBy(() -> forkliftService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
