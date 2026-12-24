package ust.servicetool.service.root.domain.contract.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.dto.ContractDto;
import ust.servicetool.service.root.domain.contract.dto.ContractSearchResultDto;
import ust.servicetool.service.root.domain.contract.exception.code.ContractExceptionCode;
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ContractServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private ContractServiceImpl contractService;

    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private AttachmentRepository attachmentRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    @MockitoBean
    private HistoryService historyService;

    private Company firstCompany;
    private Company secondCompany;

    private Region firstRegion;
    private Region secondRegion;

    private Location firstLocation;
    private Location secondLocation;

    private Truck firstTruck;
    private Truck secondTruck;
    private Attachment firstAttachment;

    private Worker adminWorker;
    private Worker coordinatorWorker;
    private ContactPerson contactPerson;

    private Contract firstContract;
    private Contract secondContract;

    @BeforeEach
    void setUp() {
        cleanDatabase();

        firstRegion = regionRepository.save(createTestRegion(1, false));
        secondRegion = regionRepository.save(createTestRegion(2, false));

        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));

        firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );

        secondLocation = locationRepository.save(
                createTestLocation(2, false, secondRegion, secondCompany)
        );

        var truckManufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.TRUCK, false)
        );

        var attachmentManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.ATTACHMENT, false)
        );
        var truckModel = modelRepository.save(createTestModel(1, truckManufacturer, false));
        var attachmentModel = modelRepository.save(createTestModel(2, attachmentManufacturer, false));

        var truckEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.TRUCK, false)
        );

        var attachmentEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.ATTACHMENT, false)
        );

        firstTruck = truckRepository.save(
                createTestTruck(
                        1,
                        truckModel,
                        truckEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondTruck = truckRepository.save(
                createTestTruck(
                        2,
                        truckModel,
                        truckEquipmentType,
                        firstLocation,
                        false
                )
        );

        firstAttachment = attachmentRepository.save(
                createTestAttachment(
                        1,
                        attachmentModel,
                        attachmentEquipmentType,
                        secondLocation,
                        false
                )
        );

        firstContract = contractRepository.save(
                createTestContract(
                        1,
                        UnitOwnershipType.SALE,
                        LocalDate.now().minusDays(30),
                        null,
                        firstCompany
                )
        );

        secondContract = contractRepository.save(
                createTestContract(
                        2,
                        UnitOwnershipType.RENTAL,
                        LocalDate.now().minusDays(100),
                        LocalDate.now().minusDays(10),
                        secondCompany
                )
        );

        firstTruck.setContract(firstContract);
        firstTruck = truckRepository.save(firstTruck);

        firstAttachment.setContract(secondContract);
        firstAttachment = attachmentRepository.save(firstAttachment);

        adminWorker = createTestWorker(
                1,
                new ArrayList<>(List.of(firstRegion, secondRegion))
        );
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        coordinatorWorker = createTestWorker(
                2,
                new ArrayList<>(List.of(firstRegion))
        );
        coordinatorWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        coordinatorWorker.setCurrentRole(Role.ROLE_SERVICE_COORDINATOR);
        coordinatorWorker = workerRepository.save(coordinatorWorker);

        contactPerson = createTestContactPerson(
                1,
                firstCompany,
                new ArrayList<>(List.of(firstLocation))
        );
        contactPerson = contactPersonRepository.save(contactPerson);

        entityManager.flush();
        entityManager.clear();

        firstContract = contractRepository.findById(firstContract.getId()).orElseThrow();
        secondContract = contractRepository.findById(secondContract.getId()).orElseThrow();
        firstTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        secondTruck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        firstAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();
        coordinatorWorker = workerRepository.findById(coordinatorWorker.getId()).orElseThrow();
        contactPerson = contactPersonRepository.findById(contactPerson.getId()).orElseThrow();

        reset(historyService, authorizedUserService);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        entityManager.clear();

        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();

        attachmentRepository.deleteAll();
        truckRepository.deleteAll();

        contractRepository.deleteAll();

        locationRepository.deleteAll();
        companyRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findById_shouldReturnContract_whenContractExists() {
        var result = contractService.findById(firstContract.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Contract::getId)
                .isEqualTo(firstContract.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenContractDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContract.getId(),
                secondContract.getId()
        );

        assertThatThrownBy(() -> contractService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void findAll_shouldReturnAllContracts_whenFilterIsEmptyAndUserIsAdmin() {
        var filter = ContractFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        ContractSearchResultDto result = contractService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getContracts()).hasSize(2);
    }

    @Test
    @Transactional
    void findAll_shouldFilterByOwnershipType() {
        var filter = ContractFilter.builder()
                .ownershipTypes(List.of(UnitOwnershipType.SALE))
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByCompanyIds() {
        var filter = ContractFilter.builder()
                .companyIds(List.of(firstCompany.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByContractStartDateMin() {
        var filter = ContractFilter.builder()
                .contractStartDateMin(LocalDate.now().minusDays(50))
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByContractStartDateMax() {
        var filter = ContractFilter.builder()
                .contractStartDateMax(LocalDate.now().minusDays(50))
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(secondContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByContractEndDateMax() {
        var filter = ContractFilter.builder()
                .contractEndDateMax(LocalDate.now().minusDays(1))
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(secondContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldReturnContractsFromWorkerRegions_whenUserIsServiceCoordinator() {
        when(authorizedUserService.getAuthorizedUser()).thenReturn(coordinatorWorker);

        var filter = ContractFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldReturnContractsFromContactPersonLocationsCompany_whenUserIsContactPerson() {
        when(authorizedUserService.getAuthorizedUser()).thenReturn(contactPerson);

        var filter = ContractFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getContracts())
                .hasSize(1)
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    void create_shouldCreateContractAndWriteHistory() {
        var dto = ContractDto.builder()
                .contractNumber("NEW-CONTRACT-1")
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now().plusDays(1))
                .contractEndDate(null)
                .description("Created contract")
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        var created = contractService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getContractNumber()).isEqualTo(dto.getContractNumber());
        assertThat(created.getOwnershipType()).isEqualTo(dto.getOwnershipType());
        assertThat(created.getContractStartDate()).isEqualTo(dto.getContractStartDate());
        assertThat(created.getContractEndDate()).isEqualTo(dto.getContractEndDate());
        assertThat(created.getDescription()).isEqualTo(dto.getDescription());
        assertThat(created.getCompany().getId()).isEqualTo(firstCompany.getId());

        verify(historyService).createHistoryForNewEntity(
                any(),
                eq(created.getId()),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.CREATE_CONTRACT)
        );

        verify(historyService, never()).createHistoryForNewLinkedEntity(
                any(), anyLong(), any(), anyLong(), any(), any()
        );
    }

    @Test
    void create_shouldIgnoreClientIdAndUnits() {
        var dto = ContractDto.builder()
                .id(firstContract.getId())
                .contractNumber("NEW-CONTRACT-IGNORED-FIELDS")
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now().plusDays(1))
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder()
                        .id(firstTruck.getId())
                        .serialNumber("CHANGED-SERIAL")
                        .build())))
                .build();

        var created = contractService.create(dto);
        entityManager.flush();
        entityManager.clear();

        assertThat(created.getId()).isNotEqualTo(firstContract.getId());
        assertThat(contractRepository.findById(firstContract.getId()))
                .get()
                .extracting(Contract::getContractNumber)
                .isEqualTo(firstContract.getContractNumber());
        var truck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        assertThat(truck.getSerialNumber()).isEqualTo(firstTruck.getSerialNumber());
        assertThat(truck.getContract().getId()).isEqualTo(firstContract.getId());
    }

    @Test
    void create_shouldThrowValidationException_whenEndDateIsBeforeStartDate() {
        var dto = ContractDto.builder()
                .contractNumber("NEW-CONTRACT-2")
                .ownershipType(UnitOwnershipType.SALE)
                .contractStartDate(LocalDate.now())
                .contractEndDate(LocalDate.now().minusDays(1))
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        assertThatThrownBy(() -> contractService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.CONTRACT_END_CANNOT_BE_BEFORE_START);

        verifyNoInteractions(historyService);
    }

    @Test
    void create_shouldAllowContract_whenStartDateEqualsEndDate() {
        var date = LocalDate.now().plusDays(5);

        var dto = ContractDto.builder()
                .contractNumber("NEW-CONTRACT-3")
                .ownershipType(UnitOwnershipType.SALE)
                .contractStartDate(date)
                .contractEndDate(date)
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        var created = contractService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getContractStartDate()).isEqualTo(date);
        assertThat(created.getContractEndDate()).isEqualTo(date);

        verify(historyService).createHistoryForNewEntity(
                any(),
                eq(created.getId()),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.CREATE_CONTRACT)
        );
    }

    @Test
    void create_shouldThrowException_whenCompanyDoesNotExist() {
        var nonExistingCompanyId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstCompany.getId(),
                secondCompany.getId()
        );

        var dto = ContractDto.builder()
                .contractNumber("NEW-CONTRACT-4")
                .ownershipType(UnitOwnershipType.SALE)
                .contractStartDate(LocalDate.now().plusDays(1))
                .contractEndDate(null)
                .company(CompanyDto.builder().id(nonExistingCompanyId).build())
                .build();

        assertThatThrownBy(() -> contractService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        verifyNoInteractions(historyService);
    }

    @Test
    void update_shouldUpdateContractAndWriteHistory() {
        var id = firstContract.getId();

        var dto = ContractDto.builder()
                .id(id)
                .contractNumber("NEW-CONTRACT-5")
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now().minusDays(10))
                .contractEndDate(LocalDate.now().plusDays(30))
                .description("Updated contract")
                .company(CompanyDto.builder().id(secondCompany.getId()).build())
                .build();

        var updated = contractService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getContractNumber()).isEqualTo(dto.getContractNumber());
        assertThat(updated.getOwnershipType()).isEqualTo(dto.getOwnershipType());
        assertThat(updated.getContractStartDate()).isEqualTo(dto.getContractStartDate());
        assertThat(updated.getContractEndDate()).isEqualTo(dto.getContractEndDate());
        assertThat(updated.getDescription()).isEqualTo(dto.getDescription());

        assertThat(updated.getCompany().getId()).isEqualTo(firstCompany.getId());

        verify(historyService).createHistoryForUpdatedEntity(
                any(),
                any(),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.UPDATE_CONTRACT)
        );

        verify(historyService, never()).createHistoryForUpdatedLinkedEntity(
                any(), any(), anyLong(), any(), anyLong(), any(), any()
        );
    }

    @Test
    void update_shouldThrowException_whenContractDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstContract.getId(),
                secondContract.getId()
        );

        var dto = ContractDto.builder()
                .id(nonExistingId)
                .contractNumber("NEW-CONTRACT-6")
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now())
                .contractEndDate(null)
                .description("Updated contract")
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        assertThatThrownBy(() -> contractService.update(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);

        verifyNoInteractions(historyService);
    }

    @Test
    void update_shouldThrowValidationException_whenEndDateIsBeforeStartDate() {
        var id = firstContract.getId();

        var dto = ContractDto.builder()
                .id(id)
                .contractNumber("NEW-CONTRACT-7")
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now())
                .contractEndDate(LocalDate.now().minusDays(1))
                .description("Invalid contract")
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        assertThatThrownBy(() -> contractService.update(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.CONTRACT_END_CANNOT_BE_BEFORE_START);

        verifyNoInteractions(historyService);
    }

    @Test
    void endContract_shouldEndContractClearUnitContractAndWriteHistoryForTruck() {
        var id = firstContract.getId();

        var ended = contractService.endContract(id);

        assertThat(ended.getContractEndDate()).isEqualTo(LocalDate.now());

        var persistedTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        assertThat(persistedTruck.getContract()).isNull();

        verify(historyService).createHistoryForUpdatedEntity(
                any(),
                any(),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT)
        );

        verify(historyService).createHistoryForUpdatedLinkedEntity(
                any(),
                any(),
                eq(firstTruck.getId()),
                eq(HistoryEntityType.TRUCK),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT_FOR_TRUCK)
        );
    }

    @Test
    void endContract_shouldThrowValidationException_whenAlreadyEnded() {
        var id = secondContract.getId();

        assertThatThrownBy(() -> contractService.endContract(id))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(historyService);
    }

    @Test
    void endContract_shouldWriteAttachmentHistory_whenLinkedUnitIsAttachment() {
        var activeAttachmentContract = contractRepository.save(
                createTestContract(
                        3,
                        UnitOwnershipType.RENTAL,
                        LocalDate.now().minusDays(5),
                        null,
                        secondCompany
                )
        );

        firstAttachment.setContract(activeAttachmentContract);
        firstAttachment = attachmentRepository.save(firstAttachment);

        entityManager.flush();
        entityManager.clear();

        var id = activeAttachmentContract.getId();

        var ended = contractService.endContract(id);

        assertThat(ended.getContractEndDate()).isEqualTo(LocalDate.now());

        var persistedAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        assertThat(persistedAttachment.getContract()).isNull();

        verify(historyService).createHistoryForUpdatedEntity(
                any(),
                any(),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT)
        );

        verify(historyService).createHistoryForUpdatedLinkedEntity(
                any(),
                any(),
                eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT_FOR_ATTACHMENT)
        );
    }

    @Test
    void endContract_shouldEndContractWithoutLinkedUnitHistory_whenContractHasNoUnits() {
        var contractWithoutUnits = contractRepository.save(
                createTestContract(
                        4,
                        UnitOwnershipType.SALE,
                        LocalDate.now().minusDays(3),
                        null,
                        firstCompany
                )
        );

        var id = contractWithoutUnits.getId();

        var ended = contractService.endContract(id);

        assertThat(ended.getContractEndDate()).isEqualTo(LocalDate.now());

        verify(historyService).createHistoryForUpdatedEntity(
                any(),
                any(),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT)
        );

        verify(historyService, never()).createHistoryForUpdatedLinkedEntity(
                any(), any(), anyLong(), any(), anyLong(), any(), any()
        );
    }

    @Test
    void updateUnits_shouldAttachAndDetachUnitsAndWriteHistory() {
        var id = firstContract.getId();

        contractService.updateUnits(id, buildUnitsDto(secondTruck.getId()));
        entityManager.flush();
        entityManager.clear();

        assertThat(truckRepository.findById(firstTruck.getId()).orElseThrow().getContract()).isNull();
        assertThat(contractRepository.findById(id).orElseThrow().getUnits())
                .extracting(BaseEntity::getId)
                .containsExactly(secondTruck.getId());

        verify(historyService).createHistoryForUpdatedEntity(
                any(),
                any(),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.ATTACH_UNITS_TO_CONTRACT)
        );
        verify(historyService).createHistoryForUpdatedLinkedEntity(
                any(),
                any(),
                eq(firstTruck.getId()),
                eq(HistoryEntityType.TRUCK),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.DETACH_TRUCK_FROM_CONTRACT)
        );
        verify(historyService).createHistoryForUpdatedLinkedEntity(
                any(),
                any(),
                eq(secondTruck.getId()),
                eq(HistoryEntityType.TRUCK),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.ATTACH_TRUCK_TO_CONTRACT)
        );
    }

    @Test
    void updateUnits_shouldDetachAllUnits_whenUnitsAreEmpty() {
        var id = firstContract.getId();

        contractService.updateUnits(id, buildUnitsDto());
        entityManager.flush();
        entityManager.clear();

        assertThat(contractRepository.findById(id).orElseThrow().getUnits()).isEmpty();
        assertThat(truckRepository.findById(firstTruck.getId())).isPresent();
    }

    @Test
    void updateUnits_shouldKeepUnit_whenUnitIsAlreadyAttachedToContract() {
        var id = firstContract.getId();

        contractService.updateUnits(id, buildUnitsDto(firstTruck.getId(), secondTruck.getId()));
        entityManager.flush();
        entityManager.clear();

        assertThat(contractRepository.findById(id).orElseThrow().getUnits())
                .extracting(BaseEntity::getId)
                .containsExactlyInAnyOrder(firstTruck.getId(), secondTruck.getId());
    }

    @Test
    void updateUnits_shouldThrowValidationException_whenContractHasBeenEnded() {
        var id = secondContract.getId();
        var dto = buildUnitsDto(secondTruck.getId());

        assertThatThrownBy(() -> contractService.updateUnits(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ContractExceptionCode.CONTRACT_HAS_BEEN_ENDED);

        verifyNoInteractions(historyService);
    }

    @Test
    void updateUnits_shouldThrowValidationException_whenUnitIsAttachedToAnotherContract() {
        var id = firstContract.getId();
        var dto = buildUnitsDto(firstAttachment.getId());

        assertThatThrownBy(() -> contractService.updateUnits(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.UNIT_IS_ALREADY_ATTACHED_TO_CONTRACT);

        verifyNoInteractions(historyService);
    }

    @Test
    void updateUnits_shouldThrowValidationException_whenUnitIsLocatedAtAnotherCompany() {
        var truck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        truck.setLocation(locationRepository.findById(secondLocation.getId()).orElseThrow());
        truckRepository.save(truck);
        entityManager.flush();
        entityManager.clear();
        var id = firstContract.getId();
        var dto = buildUnitsDto(secondTruck.getId());

        assertThatThrownBy(() -> contractService.updateUnits(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.UNIT_LOCATION_COMPANY_DIFFERS_FROM_CONTRACT);

        verifyNoInteractions(historyService);
    }

    @Test
    @Transactional
    void findAll_shouldFilterByContractNumberIgnoringCase() {
        var filter = ContractFilter.builder()
                .contractNumber("contract-1")
                .page(1)
                .pageSize(20)
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getContracts())
                .extracting(ContractDto::getId)
                .containsExactly(firstContract.getId());
    }

    @Test
    @Transactional
    void findAll_shouldSortByContractNumberDesc() {
        var filter = ContractFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("contractNumber")
                .sortDirection("DESC")
                .build();

        var result = contractService.findAll(filter);

        assertThat(result.getContracts())
                .extracting(ContractDto::getContractNumber)
                .containsExactly(secondContract.getContractNumber(), firstContract.getContractNumber());
    }

    @Test
    void create_shouldTrimContractNumber() {
        var created = contractService.create(buildContractDto("  TRIMMED-1  "));
        entityManager.flush();
        entityManager.clear();

        assertThat(contractRepository.findById(created.getId()).orElseThrow().getContractNumber())
                .isEqualTo("TRIMMED-1");
    }

    @Test
    void create_shouldThrowValidationException_whenContractNumberAlreadyExists() {
        var dto = buildContractDto(" " + firstContract.getContractNumber() + " ");

        assertThatThrownBy(() -> contractService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.CONTRACT_WITH_NUMBER_ALREADY_EXISTS);

        verifyNoInteractions(historyService);
    }

    @Test
    void update_shouldTrimContractNumber() {
        var id = firstContract.getId();

        contractService.update(id, buildContractDto("  TRIMMED-2  "));
        entityManager.flush();
        entityManager.clear();

        assertThat(contractRepository.findById(id).orElseThrow().getContractNumber()).isEqualTo("TRIMMED-2");
    }

    @Test
    void update_shouldUpdateContract_whenContractNumberIsNotChanged() {
        var id = firstContract.getId();
        var contractNumber = firstContract.getContractNumber();

        contractService.update(id, buildContractDto(contractNumber));
        entityManager.flush();
        entityManager.clear();

        var persisted = contractRepository.findById(id).orElseThrow();
        assertThat(persisted.getContractNumber()).isEqualTo(contractNumber);
        assertThat(persisted.getOwnershipType()).isEqualTo(UnitOwnershipType.RENTAL);
    }

    @Test
    void update_shouldThrowValidationException_whenContractNumberBelongsToAnotherContract() {
        var id = firstContract.getId();
        var dto = buildContractDto(" " + secondContract.getContractNumber() + " ");

        assertThatThrownBy(() -> contractService.update(id, dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ContractExceptionCode.CONTRACT_WITH_NUMBER_ALREADY_EXISTS);

        verifyNoInteractions(historyService);
    }

    private ContractDto buildContractDto(String contractNumber) {
        return ContractDto.builder()
                .contractNumber(contractNumber)
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now())
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();
    }

    private ContractDto buildUnitsDto(Long... unitIds) {
        var units = Arrays.stream(unitIds)
                .<UnitBaseInfoDto>map(unitId -> UnitBaseInfoDto.builder().id(unitId).build())
                .toList();
        return ContractDto.builder()
                .units(units)
                .build();
    }
}
