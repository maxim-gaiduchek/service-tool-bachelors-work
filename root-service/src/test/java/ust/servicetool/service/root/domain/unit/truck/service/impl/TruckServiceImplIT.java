package ust.servicetool.service.root.domain.unit.truck.service.impl;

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
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.contract.exception.code.ContractExceptionCode;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.exception.code.ModelExceptionCode;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckFullInfoDto;
import ust.servicetool.service.root.domain.unit.truck.filter.TruckFilter;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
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
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class TruckServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private TruckServiceImpl truckService;

    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private AttachmentRepository attachmentRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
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
    private Model firstModel;
    private Model secondModel;
    private Model otherTypeModel;

    private EquipmentType firstEquipmentType;
    private EquipmentType secondEquipmentType;

    private Truck firstTruck;
    private Truck secondTruck;

    private Attachment firstAttachment;
    private Attachment secondAttachment;
    private Attachment thirdAttachment;

    private Worker adminWorker;

    private Location firstLocation;
    private Location secondLocation;

    @BeforeEach
    void setUp() {
        contractRepository.deleteAll();
        attachmentRepository.deleteAll();
        truckRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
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
                createTestManufacturer(1, UnitType.TRUCK, false)
        );
        secondManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.TRUCK, false)
        );
        firstModel = modelRepository.save(createTestModel(1, firstManufacturer, false));
        secondModel = modelRepository.save(createTestModel(2, secondManufacturer, false));

        firstEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.TRUCK, false)
        );
        secondEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.TRUCK, false)
        );

        var attachmentManufacturer = manufacturerRepository.save(
                createTestManufacturer(3, UnitType.ATTACHMENT, false)
        );
        otherTypeModel = modelRepository.save(createTestModel(3, attachmentManufacturer, false));
        var attachmentEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.ATTACHMENT, false)
        );

        firstTruck = createTestTruck(
                1,
                firstModel,
                firstEquipmentType,
                firstLocation,
                false
        );
        firstTruck.setOperatingHours(100L);
        firstTruck = truckRepository.save(firstTruck);

        secondTruck = createTestTruck(
                2,
                secondModel,
                secondEquipmentType,
                secondLocation,
                false
        );
        secondTruck.setOperatingHours(200L);
        secondTruck = truckRepository.save(secondTruck);

        firstAttachment = attachmentRepository.save(
                createTestAttachment(
                        1,
                        otherTypeModel,
                        attachmentEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondAttachment = attachmentRepository.save(
                createTestAttachment(
                        2,
                        otherTypeModel,
                        attachmentEquipmentType,
                        secondLocation,
                        false
                )
        );

        thirdAttachment = attachmentRepository.save(
                createTestAttachment(
                        3,
                        otherTypeModel,
                        attachmentEquipmentType,
                        firstLocation,
                        false
                )
        );

        firstTruck.getAttachments().clear();
        firstTruck.getAttachments().add(firstAttachment);

        secondTruck.getAttachments().clear();
        secondTruck.getAttachments().add(secondAttachment);

        firstTruck = truckRepository.save(firstTruck);
        secondTruck = truckRepository.save(secondTruck);

        adminWorker = createTestWorker(1, new ArrayList<>(List.of(firstRegion)));
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        entityManager.flush();
        entityManager.clear();

        firstTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        secondTruck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        firstAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        secondAttachment = attachmentRepository.findById(secondAttachment.getId()).orElseThrow();
        thirdAttachment = attachmentRepository.findById(thirdAttachment.getId()).orElseThrow();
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

        firstTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        secondTruck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        firstAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        secondAttachment = attachmentRepository.findById(secondAttachment.getId()).orElseThrow();
        thirdAttachment = attachmentRepository.findById(thirdAttachment.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        reset(historyService, authorizedUserService);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
    }

    @AfterEach
    void tearDown() {
        entityManager.clear();

        entityManager.flush();
        entityManager.clear();

        attachmentRepository.deleteAll();
        truckRepository.deleteAll();
        contractRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnTruck_whenEntityExists() {
        var result = truckService.findById(firstTruck.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Truck::getId)
                .isEqualTo(firstTruck.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstTruck.getId(),
                secondTruck.getId()
        );

        assertThatThrownBy(() -> truckService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllEntities_whenAllIdsExist() {
        var ids = List.of(firstTruck.getId(), secondTruck.getId());

        var result = truckService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Truck::getId)
                .containsExactlyInAnyOrder(firstTruck.getId(), secondTruck.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenSomeIdDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstTruck.getId(),
                secondTruck.getId()
        );
        var ids = List.of(firstTruck.getId(), nonExistingId);

        assertThatThrownBy(() -> truckService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllTrucks_whenFilterIsEmpty() {
        var filter = TruckFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getNumber()).isZero();
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterBySerialNumber() {
        var filter = TruckFilter.builder()
                .serialNumber("TRUCK-SERIAL")
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent())
                .hasSize(2)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId(), firstTruck.getId());
    }

    @Test
    void findAll_shouldFilterByModel() {
        var filter = TruckFilter.builder()
                .model(secondModel.getName().toLowerCase())
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMin() {
        var filter = TruckFilter.builder()
                .yearOfProductionMin(secondTruck.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMax() {
        var filter = TruckFilter.builder()
                .yearOfProductionMax(firstTruck.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(firstTruck.getId());
    }

    @Test
    void findAll_shouldFilterByModelIds() {
        var filter = TruckFilter.builder()
                .modelIds(List.of(secondModel.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId());
    }

    @Test
    void findAll_shouldFilterByManufacturerIds() {
        var filter = TruckFilter.builder()
                .manufacturerIds(List.of(firstManufacturer.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(firstTruck.getId());
    }

    @Test
    void findAll_shouldFilterByEquipmentTypeIds() {
        var filter = TruckFilter.builder()
                .equipmentTypeIds(List.of(secondEquipmentType.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId());
    }

    @Test
    void findAll_shouldFilterByOperatingHoursMin() {
        var filter = TruckFilter.builder()
                .operatingHoursMin(150L)
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(secondTruck.getId());
    }

    @Test
    void findAll_shouldFilterByOperatingHoursMax() {
        var filter = TruckFilter.builder()
                .operatingHoursMax(100L)
                .page(1)
                .pageSize(20)
                .build();

        var result = truckService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Truck::getId)
                .containsExactly(firstTruck.getId());
    }

    @Test
    void create_shouldCreateTruck_andWriteHistory() {
        var dto = TruckDto.builder()
                .serialNumber("NEW-TRUCK-1")
                .yearOfProduction(2025)
                .description("New truck")
                .operatingHours(123L)
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var created = truckService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(created.getOperatingHours()).isEqualByComparingTo(dto.getOperatingHours());
        assertThat(created.getManufacturer().getId()).isEqualTo(firstManufacturer.getId());
        assertThat(created.getEquipmentType().getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(created.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.CREATE_TRUCK));
    }

    @Test
    void create_shouldAttachContract_whenContractBelongsToLocationCompany() {
        var contract = saveContract(10, firstLocation.getCompany(), null);

        var created = truckService.create(newTruckDto("NEW-TRUCK-CONTRACT", contract.getId()));

        assertThat(created.getContract().getId()).isEqualTo(contract.getId());
    }

    @Test
    void create_shouldThrowValidationException_whenContractBelongsToAnotherCompany() {
        var anotherCompany = companyRepository.save(createTestCompany(10, false));
        var contract = saveContract(11, anotherCompany, null);
        var dto = newTruckDto("NEW-TRUCK-FOREIGN", contract.getId());

        assertThatThrownBy(() -> truckService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.UNIT_LOCATION_COMPANY_DIFFERS_FROM_CONTRACT);
    }

    @Test
    void create_shouldThrowValidationException_whenContractHasEnded() {
        var contract = saveContract(12, firstLocation.getCompany(), LocalDate.now().minusDays(1));
        var dto = newTruckDto("NEW-TRUCK-ENDED", contract.getId());

        assertThatThrownBy(() -> truckService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ContractExceptionCode.CONTRACT_HAS_BEEN_ENDED);
    }

    private Contract saveContract(int index, Company company, LocalDate endDate) {
        var contract = contractRepository.save(createTestContract(index, UnitOwnershipType.RENTAL,
                LocalDate.now().minusDays(30), endDate, company));
        entityManager.flush();
        return contract;
    }

    private TruckDto newTruckDto(String serialNumber, Long contractId) {
        return TruckDto.builder()
                .serialNumber(serialNumber)
                .yearOfProduction(2025)
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .contract(ContractBaseInfoDto.builder().id(contractId).build())
                .build();
    }

    @Test
    void create_shouldThrowException_whenModelDoesNotExist() {
        var nonExistingModelId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstModel.getId(),
                secondModel.getId(),
                otherTypeModel.getId()
        );

        var dto = TruckDto.builder()
                .serialNumber("NEW-TRUCK-1")
                .yearOfProduction(2025)
                .description("New truck")
                .operatingHours(123L)
                .model(ModelDto.builder().id(nonExistingModelId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> truckService.create(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_DOES_NOT_EXIST);
    }

    @Test
    void create_shouldThrowValidationException_whenModelIsForAnotherUnitType() {
        var dto = TruckDto.builder()
                .serialNumber("NEW-TRUCK-1")
                .yearOfProduction(2025)
                .description("New truck")
                .operatingHours(123L)
                .model(ModelDto.builder().id(otherTypeModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> truckService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_IS_NOT_FOR_UNIT_TYPE);
    }

    @Test
    void create_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var dto = TruckDto.builder()
                .serialNumber("NEW-TRUCK-1")
                .yearOfProduction(2025)
                .description("New truck")
                .operatingHours(123L)
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> truckService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateTruck_andWriteHistory() {
        var id = firstTruck.getId();
        var dto = TruckDto.builder()
                .id(id)
                .serialNumber("UPDATED-TRUCK-1")
                .yearOfProduction(2030)
                .description("Updated truck")
                .operatingHours(999L)
                .model(ModelDto.builder().id(secondModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var updated = truckService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(updated.getModel().getId()).isEqualTo(secondModel.getId());
        assertThat(updated.getYearOfProduction()).isEqualTo(dto.getYearOfProduction());
        assertThat(updated.getDescription()).isEqualTo(dto.getDescription());
        assertThat(updated.getOperatingHours()).isEqualByComparingTo(dto.getOperatingHours());
        assertThat(updated.getManufacturer().getId()).isEqualTo(secondManufacturer.getId());
        assertThat(updated.getEquipmentType().getId()).isEqualTo(secondEquipmentType.getId());
        assertThat(updated.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.UPDATE_TRUCK));
    }

    @Test
    void update_shouldThrowException_whenModelDoesNotExist() {
        var nonExistingModelId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstModel.getId(),
                secondModel.getId(),
                otherTypeModel.getId()
        );

        var id = firstTruck.getId();
        var dto = TruckDto.builder()
                .id(id)
                .serialNumber("UPDATED-TRUCK-1")
                .yearOfProduction(2030)
                .description("Updated truck")
                .operatingHours(999L)
                .model(ModelDto.builder().id(nonExistingModelId).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> truckService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var id = firstTruck.getId();
        var dto = TruckDto.builder()
                .id(id)
                .serialNumber("UPDATED-TRUCK-1")
                .yearOfProduction(2030)
                .description("Updated truck")
                .operatingHours(999L)
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> truckService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void attachAttachments_shouldDetachOldAndAttachNewAttachment_andWriteHistory() {
        var id = firstTruck.getId();
        var dto = TruckFullInfoDto.builder()
                .id(id)
                .attachments(new ArrayList<>(List.of(
                        AttachmentDto.builder().id(thirdAttachment.getId()).build()
                )))
                .build();

        var updated = truckService.attachAttachments(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getAttachments())
                .extracting(Attachment::getId)
                .containsExactly(thirdAttachment.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.ATTACH_ATTACHMENTS_TO_TRUCK));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(id), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.DETACH_ATTACHMENT_FROM_TRUCK));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(thirdAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(id), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.ATTACH_ATTACHMENT_TO_TRUCK));
    }

    @Test
    void attachAttachments_shouldThrowException_whenAttachmentDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstAttachment.getId(),
                secondAttachment.getId(),
                thirdAttachment.getId()
        );

        var id = firstTruck.getId();
        var dto = TruckFullInfoDto.builder()
                .id(id)
                .attachments(new ArrayList<>(List.of(
                        AttachmentDto.builder().id(nonExistingId).build()
                )))
                .build();

        assertThatThrownBy(() -> truckService.attachAttachments(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void attachAttachments_shouldThrowValidationException_whenAttachmentAlreadyUsedByAnotherTruck() {
        var id = firstTruck.getId();
        var dto = TruckFullInfoDto.builder()
                .id(id)
                .attachments(new ArrayList<>(List.of(
                        AttachmentDto.builder().id(secondAttachment.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> truckService.attachAttachments(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void delete_shouldSoftDeleteTruck_andWriteHistory() {
        var id = firstTruck.getId();

        truckService.delete(id);

        var deleted = truckRepository.findById(id);

        assertThat(deleted)
                .isPresent()
                .get()
                .satisfies(truck -> assertThat(truck.getDeleted()).isTrue());

        verify(historyService).createHistoryForDeletedEntity(any(), any(), eq(id), eq(HistoryEntityType.TRUCK),
                eq(HistoryAction.DELETE_TRUCK));
    }

    @Test
    void delete_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstTruck.getId(),
                secondTruck.getId()
        );

        assertThatThrownBy(() -> truckService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
