package ust.servicetool.service.root.domain.contract.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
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
import ust.servicetool.service.root.domain.contract.filter.ContractFilter;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.repository.ForkliftComponentRepository;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.repository.ForkliftRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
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
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.component.datafactory.ForkliftComponentTestData.createTestForkliftComponent;
import static ust.servicetool.service.root.domain.unit.forklift.datafactory.ForkliftTestData.createTestForklift;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ContractServiceImplTest extends AbstractIntegrationTest {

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
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private ForkliftRepository forkliftRepository;
    @Autowired
    private ForkliftComponentRepository forkliftComponentRepository;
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

    private Forklift firstForklift;
    private Forklift secondForklift;
    private ForkliftComponent firstForkliftComponent;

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

        var forkliftManufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.FORKLIFT, false)
        );

        var componentManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.FORKLIFT_COMPONENT, false)
        );

        var forkliftEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.FORKLIFT, false)
        );

        var componentEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.FORKLIFT_COMPONENT, false)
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
                        firstLocation,
                        false
                )
        );

        firstForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        1,
                        componentManufacturer,
                        componentEquipmentType,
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

        firstForklift.setContract(firstContract);
        firstForklift = forkliftRepository.save(firstForklift);

        firstForkliftComponent.setContract(secondContract);
        firstForkliftComponent = forkliftComponentRepository.save(firstForkliftComponent);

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
        firstForklift = forkliftRepository.findById(firstForklift.getId()).orElseThrow();
        secondForklift = forkliftRepository.findById(secondForklift.getId()).orElseThrow();
        firstForkliftComponent = forkliftComponentRepository.findById(firstForkliftComponent.getId()).orElseThrow();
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
        entityManager.createNativeQuery("delete from unit_to_contract").executeUpdate();
        entityManager.createNativeQuery("delete from unit_to_location").executeUpdate();

        entityManager.flush();
        entityManager.clear();

        contractRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        forkliftComponentRepository.deleteAll();
        forkliftRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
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
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now().plusDays(1))
                .contractEndDate(null)
                .description("Created contract")
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        var created = contractService.create(dto);

        assertThat(created.getId()).isNotNull();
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
    void create_shouldThrowValidationException_whenEndDateIsBeforeStartDate() {
        var dto = ContractDto.builder()
                .ownershipType(UnitOwnershipType.SALE)
                .contractStartDate(LocalDate.now())
                .contractEndDate(LocalDate.now().minusDays(1))
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        assertThatThrownBy(() -> contractService.create(dto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(historyService);
    }

    @Test
    void create_shouldAllowContract_whenStartDateEqualsEndDate() {
        var date = LocalDate.now().plusDays(5);

        var dto = ContractDto.builder()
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
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now().minusDays(10))
                .contractEndDate(LocalDate.now().plusDays(30))
                .description("Updated contract")
                .company(CompanyDto.builder().id(secondCompany.getId()).build())
                .build();

        var updated = contractService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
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
                .ownershipType(UnitOwnershipType.RENTAL)
                .contractStartDate(LocalDate.now())
                .contractEndDate(LocalDate.now().minusDays(1))
                .description("Invalid contract")
                .company(CompanyDto.builder().id(firstCompany.getId()).build())
                .build();

        assertThatThrownBy(() -> contractService.update(id, dto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(historyService);
    }

    @Test
    void endContract_shouldEndContractClearUnitContractAndWriteHistoryForForklift() {
        var id = firstContract.getId();

        var ended = contractService.endContract(id);

        assertThat(ended.getContractEndDate()).isEqualTo(LocalDate.now());

        var persistedForklift = forkliftRepository.findById(firstForklift.getId()).orElseThrow();
        assertThat(persistedForklift.getContract()).isNull();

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
                eq(firstForklift.getId()),
                eq(HistoryEntityType.FORKLIFT),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT_FOR_FORKLIFT)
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
    void endContract_shouldWriteForkliftComponentHistory_whenLinkedUnitIsForkliftComponent() {
        var activeComponentContract = contractRepository.save(
                createTestContract(
                        3,
                        UnitOwnershipType.RENTAL,
                        LocalDate.now().minusDays(5),
                        null,
                        secondCompany
                )
        );

        firstForkliftComponent.setContract(activeComponentContract);
        firstForkliftComponent = forkliftComponentRepository.save(firstForkliftComponent);

        entityManager.flush();
        entityManager.clear();

        var id = activeComponentContract.getId();

        var ended = contractService.endContract(id);

        assertThat(ended.getContractEndDate()).isEqualTo(LocalDate.now());

        var persistedComponent = forkliftComponentRepository.findById(firstForkliftComponent.getId()).orElseThrow();
        assertThat(persistedComponent.getContract()).isNull();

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
                eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT),
                eq(id),
                eq(HistoryEntityType.CONTRACT),
                eq(HistoryAction.END_CONTRACT_FOR_FORKLIFT_COMPONENT)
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
}
