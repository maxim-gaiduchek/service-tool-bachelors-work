package ust.servicetool.service.root.domain.request.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.dto.ServiceRequestDto;
import ust.servicetool.service.root.domain.request.filter.ServiceRequestFilter;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.repository.ForkliftComponentRepository;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.repository.ForkliftRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import ust.servicetool.service.root.service.ChatsService;

import java.time.LocalDate;
import java.time.LocalTime;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestStatusTestData.createTestServiceRequestStatus;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestTypeTestData.createTestServiceRequestType;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.request.datafactory.ServiceRequestTestData.createTestServiceRequest;
import static ust.servicetool.service.root.domain.unit.component.datafactory.ForkliftComponentTestData.createTestForkliftComponent;
import static ust.servicetool.service.root.domain.unit.forklift.datafactory.ForkliftTestData.createTestForklift;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ServiceRequestServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private ServiceRequestServiceImpl serviceRequestService;

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    @Autowired
    private ServiceRequestTypeRepository serviceRequestTypeRepository;
    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ContractRepository contractRepository;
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

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    @MockitoBean
    private HistoryService historyService;

    @MockitoBean
    private ChatsService chatsService;

    @MockitoBean
    private SecurityProvider securityProvider;

    private Forklift firstForklift;
    private Forklift secondForklift;
    private ForkliftComponent firstForkliftComponent;

    private ContactPerson firstContactPerson;
    private ContactPerson secondContactPerson;

    private ServiceRequestType regularType;
    private ServiceRequestType emergencyType;

    private ServiceRequestStatus defaultStatus;
    private ServiceRequestStatus emergencyStatus;
    private ServiceRequestStatus closingStatus;

    private ServiceRequest firstServiceRequest;
    private ServiceRequest secondServiceRequest;

    @BeforeEach
    void setUp() {
        serviceRequestRepository.deleteAll();
        contractRepository.deleteAll();
        serviceRequestTypeRepository.deleteAll();
        serviceRequestStatusRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        forkliftRepository.deleteAll();
        forkliftComponentRepository.deleteAll();
        manufacturerRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        companyRepository.deleteAll();
        locationRepository.deleteAll();
        regionRepository.deleteAll();

        var firstRegion = regionRepository.save(createTestRegion(1, false));
        var secondRegion = regionRepository.save(createTestRegion(2, false));

        var firstCompany = companyRepository.save(createTestCompany(1, false));
        var secondCompany = companyRepository.save(createTestCompany(2, false));

        var firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );
        var secondLocation = locationRepository.save(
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
                        secondLocation,
                        false
                )
        );

        firstForkliftComponent = forkliftComponentRepository.save(
                createTestForkliftComponent(
                        1,
                        componentManufacturer,
                        componentEquipmentType,
                        firstLocation,
                        false
                )
        );

        firstContactPerson = createTestContactPerson(
                1,
                firstCompany,
                new ArrayList<>(List.of(firstLocation))
        );
        firstContactPerson.setFirstName("John");
        firstContactPerson.setLastName("Doe");
        firstContactPerson.setMiddleName("A");
        firstContactPerson.setEmail("john.doe@example.com");
        firstContactPerson.setPhone("111111111");
        firstContactPerson.setSex(Sex.MALE);
        firstContactPerson = contactPersonRepository.save(firstContactPerson);

        secondContactPerson = createTestContactPerson(
                2,
                secondCompany,
                new ArrayList<>(List.of(secondLocation))
        );
        secondContactPerson.setFirstName("Jane");
        secondContactPerson.setLastName("Smith");
        secondContactPerson.setMiddleName("B");
        secondContactPerson.setEmail("jane.smith@example.com");
        secondContactPerson.setPhone("222222222");
        secondContactPerson.setSex(Sex.FEMALE);
        secondContactPerson = contactPersonRepository.save(secondContactPerson);

        var adminWorker = createTestWorker(1, new ArrayList<>(List.of(firstRegion)));
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        var coordinatorWorker = createTestWorker(2, new ArrayList<>(List.of(firstRegion)));
        coordinatorWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        coordinatorWorker.setCurrentRole(Role.ROLE_SERVICE_COORDINATOR);
        workerRepository.save(coordinatorWorker);

        regularType = serviceRequestTypeRepository.save(
                createTestServiceRequestType(1, false, false)
        );
        emergencyType = serviceRequestTypeRepository.save(
                createTestServiceRequestType(2, false, true)
        );

        defaultStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false)
        );
        emergencyStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(2, ServiceRequestStatusGroup.IN_PROGRESS, false, false, true)
        );
        closingStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(3, ServiceRequestStatusGroup.SUCCESSFUL, false, false, false)
        );

        contractRepository.save(
                createTestContract(
                        1,
                        UnitOwnershipType.SALE,
                        LocalDate.now().minusDays(30),
                        null,
                        firstCompany
                )
        );

        contractRepository.save(
                createTestContract(
                        2,
                        UnitOwnershipType.RENTAL,
                        LocalDate.now().minusDays(20),
                        null,
                        firstCompany
                )
        );

        firstServiceRequest = serviceRequestRepository.save(
                createTestServiceRequest(
                        1,
                        "Forklift issue",
                        LocalDate.now().plusDays(2),
                        LocalTime.of(10, 0),
                        null,
                        regularType,
                        defaultStatus,
                        new ArrayList<>(List.of(firstForklift)),
                        firstContactPerson
                )
        );

        secondServiceRequest = serviceRequestRepository.save(
                createTestServiceRequest(
                        2,
                        "Component issue",
                        LocalDate.now().plusDays(3),
                        LocalTime.of(12, 0),
                        null,
                        emergencyType,
                        emergencyStatus,
                        new ArrayList<>(List.of(firstForkliftComponent)),
                        firstContactPerson
                )
        );

        reset(historyService, chatsService, authorizedUserService, securityProvider);

        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
        when(securityProvider.fetchUserId()).thenReturn(firstContactPerson.getId());
    }

    @AfterEach
    void tearDown() {
        serviceRequestRepository.deleteAll();
        contractRepository.deleteAll();
        serviceRequestTypeRepository.deleteAll();
        serviceRequestStatusRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        forkliftRepository.deleteAll();
        forkliftComponentRepository.deleteAll();
        manufacturerRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnServiceRequest_whenServiceRequestExists() {
        var result = serviceRequestService.findById(firstServiceRequest.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(ServiceRequest::getId)
                .isEqualTo(firstServiceRequest.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenServiceRequestDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstServiceRequest.getId(),
                secondServiceRequest.getId()
        );

        assertThatThrownBy(() -> serviceRequestService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void findAll_shouldReturnAllServiceRequests_whenFilterIsEmpty() {
        var filter = ServiceRequestFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getServiceRequests()).hasSize(2);
    }

    @Test
    @Transactional
    void findAll_shouldFilterByRequestTypeIds() {
        var filter = ServiceRequestFilter.builder()
                .requestTypeIds(List.of(regularType.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getServiceRequests())
                .hasSize(1)
                .extracting(ServiceRequestDto::getId)
                .containsExactly(firstServiceRequest.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByRequestStatusIds() {
        var filter = ServiceRequestFilter.builder()
                .requestStatusIds(List.of(emergencyStatus.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getServiceRequests())
                .hasSize(1)
                .extracting(ServiceRequestDto::getId)
                .containsExactly(secondServiceRequest.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByRequestStatusGroups() {
        var filter = ServiceRequestFilter.builder()
                .requestStatusGroups(List.of(ServiceRequestStatusGroup.PENDING))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getServiceRequests())
                .hasSize(1)
                .extracting(ServiceRequestDto::getId)
                .containsExactly(firstServiceRequest.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByUnitIds() {
        var filter = ServiceRequestFilter.builder()
                .unitIds(List.of(firstForkliftComponent.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getServiceRequests())
                .hasSize(1)
                .extracting(ServiceRequestDto::getId)
                .containsExactly(secondServiceRequest.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByCreatedByContactPersonIds() {
        var filter = ServiceRequestFilter.builder()
                .createdByContactPersonIds(List.of(firstContactPerson.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getServiceRequests()).hasSize(2);
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllRequests_whenAllIdsExist() {
        var ids = List.of(firstServiceRequest.getId(), secondServiceRequest.getId());

        var result = serviceRequestService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(ServiceRequest::getId)
                .containsExactlyInAnyOrder(firstServiceRequest.getId(), secondServiceRequest.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenSomeIdDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstServiceRequest.getId(),
                secondServiceRequest.getId()
        );
        var ids = List.of(firstServiceRequest.getId(), nonExistingId);

        assertThatThrownBy(() -> serviceRequestService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_shouldCreateServiceRequestForForklift_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Created request")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(14, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(secondForklift.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRequestType().getId()).isEqualTo(regularType.getId());
        assertThat(created.getRequestStatus().getId()).isEqualTo(defaultStatus.getId());
        assertThat(created.getCreatedByContactPerson().getId()).isEqualTo(firstContactPerson.getId());
        assertThat(created.getUnits())
                .extracting(Unit::getId)
                .containsExactly(secondForklift.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(secondForklift.getId()),
                eq(HistoryEntityType.FORKLIFT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST_FOR_FORKLIFT));
    }

    @Test
    void create_shouldWriteHistoryForForkliftComponent() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Created component request")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(15, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstForkliftComponent.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getUnits())
                .extracting(BaseEntity::getId)
                .containsExactly(firstForkliftComponent.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT));
    }

    @Test
    void createEmergency_shouldCreateServiceRequestForForklift_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Emergency forklift")
                .preferredExecutionDate(LocalDate.now().plusDays(1))
                .preferredExecutionTime(LocalTime.of(8, 0))
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(secondForklift.getId()).build())))
                .build();

        var created = serviceRequestService.createEmergency(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRequestType().getId()).isEqualTo(emergencyType.getId());
        assertThat(created.getRequestStatus().getId()).isEqualTo(emergencyStatus.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(secondForklift.getId()),
                eq(HistoryEntityType.FORKLIFT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT));
    }

    @Test
    void createEmergency_shouldCreateServiceRequestForForkliftComponent_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Emergency component")
                .preferredExecutionDate(LocalDate.now().plusDays(1))
                .preferredExecutionTime(LocalTime.of(9, 0))
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstForkliftComponent.getId()).build())))
                .build();

        var created = serviceRequestService.createEmergency(dto);

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT));
    }

    @Test
    @Disabled
    void create_shouldThrowValidationException_whenUnitIsNotServiceable() {
        var nonServiceableUnit = firstForklift;
        nonServiceableUnit.setType(null);

        var dto = ServiceRequestDto.builder()
                .issueDescription("Invalid request")
                .preferredExecutionDate(LocalDate.now().plusDays(2))
                .preferredExecutionTime(LocalTime.of(10, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(nonServiceableUnit.getId()).build())))
                .build();

        assertThatThrownBy(() -> serviceRequestService.create(dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldUpdateServiceRequest_andWriteHistory() {
        var id = firstServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .issueDescription("Updated issue")
                .preferredExecutionDate(LocalDate.now().plusDays(7))
                .preferredExecutionTime(LocalTime.of(16, 0))
                .requestType(ServiceRequestTypeDto.builder().id(emergencyType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(emergencyStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstForklift.getId()).build())))
                .build();

        var updated = serviceRequestService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getIssueDescription()).isEqualTo(dto.getIssueDescription());
        assertThat(updated.getRequestType().getId()).isEqualTo(emergencyType.getId());
        assertThat(updated.getRequestStatus().getId()).isEqualTo(emergencyStatus.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstForklift.getId()),
                eq(HistoryEntityType.FORKLIFT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST_FOR_FORKLIFT));
    }

    @Test
    void updateStatus_shouldUpdateStatus_andWriteHistoryForForkliftComponent() {
        var id = secondServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build();

        var updated = serviceRequestService.updateStatus(id, dto);

        assertThat(updated.getRequestStatus().getId()).isEqualTo(closingStatus.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT));
    }

    @Test
    void close_shouldCloseRequest_andWriteHistory_andSendChatEvent() {
        var id = firstServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .resultComment("Done")
                .build();

        var closed = serviceRequestService.close(id, dto);

        assertThat(closed.getRequestStatus().getId()).isEqualTo(closingStatus.getId());
        assertThat(closed.getResultComment()).isEqualTo("Done");

        verify(chatsService).sendServiceRequestClosed(id, true);

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CLOSE_SERVICE_REQUEST));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstForklift.getId()),
                eq(HistoryEntityType.FORKLIFT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CLOSE_SERVICE_REQUEST_FOR_FORKLIFT));
    }

    @Test
    void close_shouldWriteHistoryForForkliftComponent() {
        var id = secondServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .resultComment("Closed component")
                .build();

        serviceRequestService.close(id, dto);

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstForkliftComponent.getId()),
                eq(HistoryEntityType.FORKLIFT_COMPONENT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CLOSE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT));
    }

    @Test
    void close_shouldThrowValidationException_whenStatusIsNotClosing() {
        var id = firstServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .resultComment("Invalid close")
                .build();

        assertThatThrownBy(() -> serviceRequestService.close(id, dto))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(chatsService);
    }

    @Test
    @Transactional
    void findAllUsersRelatedToServiceRequest_shouldReturnMappedUsers() {
        var id = firstServiceRequest.getId();

        ServiceRequestUsersDto result = serviceRequestService.findAllUsersRelatedToServiceRequest(id);

        assertThat(result).isNotNull();
    }
}
