package ust.servicetool.service.root.domain.request.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.ServiceRequestUnitEmailDto;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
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
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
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
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.Worker;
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
import static org.mockito.ArgumentMatchers.anyString;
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
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestStatusTestData.createTestServiceRequestStatus;
import static ust.servicetool.service.root.domain.general.datafactory.ServiceRequestTypeTestData.createTestServiceRequestType;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.request.datafactory.ServiceRequestTestData.createTestServiceRequest;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class ServiceRequestServiceImplIT extends AbstractIntegrationTest {

    private static final String NEW_SERVICE_REQUEST_QUEUE = "notification.send-new-service-request";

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
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private AttachmentRepository attachmentRepository;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    @MockitoBean
    private HistoryService historyService;

    @MockitoBean
    private ChatsService chatsService;

    @MockitoBean
    private SecurityProvider securityProvider;

    @Autowired
    private AmqpService amqpService;

    private Truck firstTruck;
    private Truck secondTruck;
    private Attachment firstAttachment;

    private ContactPerson firstContactPerson;
    private ContactPerson secondContactPerson;

    private Worker coordinatorWorker;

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
        truckRepository.deleteAll();
        attachmentRepository.deleteAll();
        modelRepository.deleteAll();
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
                        secondLocation,
                        false
                )
        );

        firstAttachment = attachmentRepository.save(
                createTestAttachment(
                        1,
                        attachmentModel,
                        attachmentEquipmentType,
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

        coordinatorWorker = createTestWorker(2, new ArrayList<>(List.of(firstRegion)));
        coordinatorWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        coordinatorWorker.setCurrentRole(Role.ROLE_SERVICE_COORDINATOR);
        coordinatorWorker = workerRepository.save(coordinatorWorker);

        var coordinatorWithoutAuth = createTestWorker(3, new ArrayList<>(List.of(firstRegion)));
        coordinatorWithoutAuth.setAuthEnabled(false);
        workerRepository.save(coordinatorWithoutAuth);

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
                        "Truck issue",
                        LocalDate.now().plusDays(2),
                        LocalTime.of(10, 0),
                        null,
                        regularType,
                        defaultStatus,
                        new ArrayList<>(List.of(firstTruck)),
                        firstContactPerson
                )
        );

        secondServiceRequest = serviceRequestRepository.save(
                createTestServiceRequest(
                        2,
                        "Attachment issue",
                        LocalDate.now().plusDays(3),
                        LocalTime.of(12, 0),
                        null,
                        emergencyType,
                        emergencyStatus,
                        new ArrayList<>(List.of(firstAttachment)),
                        firstContactPerson
                )
        );

        reset(historyService, chatsService, authorizedUserService, securityProvider, amqpService);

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
        truckRepository.deleteAll();
        attachmentRepository.deleteAll();
        modelRepository.deleteAll();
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

        assertThat(result.getNumber()).isZero();
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @Transactional
    void findAll_shouldReturnAllServiceRequests_whenUserIsManagerWithoutRegions() {
        var manager = createTestWorker(5, new ArrayList<>());
        manager.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)));
        manager.setCurrentRole(Role.ROLE_SERVICE_MANAGER);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(workerRepository.save(manager));
        var filter = ServiceRequestFilter.builder().page(1).pageSize(20).build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(2L);
    }

    @Test
    @Transactional
    void findAll_shouldReturnRequestOnce_whenSeveralOfItsUnitsMatchFilterAndSort() {
        var multiUnitRequest = serviceRequestRepository.saveAndFlush(createTestServiceRequest(3, "Several units",
                LocalDate.now().plusDays(4), LocalTime.of(9, 0), null, regularType, defaultStatus,
                new ArrayList<>(List.of(firstTruck, secondTruck)), firstContactPerson));
        var filter = ServiceRequestFilter.builder()
                .unitIds(List.of(firstTruck.getId(), secondTruck.getId()))
                .sortBy("unit")
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent())
                .extracting(ServiceRequest::getId)
                .containsExactlyInAnyOrder(firstServiceRequest.getId(), multiUnitRequest.getId());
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

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ServiceRequest::getId)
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

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ServiceRequest::getId)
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

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ServiceRequest::getId)
                .containsExactly(firstServiceRequest.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByUnitIds() {
        var filter = ServiceRequestFilter.builder()
                .unitIds(List.of(firstAttachment.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = serviceRequestService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(ServiceRequest::getId)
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

        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent()).hasSize(2);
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
    void create_shouldCreateServiceRequestForTruck_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Created request")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(14, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(secondTruck.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRequestType().getId()).isEqualTo(regularType.getId());
        assertThat(created.getRequestStatus().getId()).isEqualTo(defaultStatus.getId());
        assertThat(created.getCreatedByContactPerson().getId()).isEqualTo(firstContactPerson.getId());
        assertThat(created.getUnits())
                .extracting(Unit::getId)
                .containsExactly(secondTruck.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(secondTruck.getId()),
                eq(HistoryEntityType.TRUCK), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST_FOR_TRUCK));
        verify(amqpService, never()).sendAfterCommit(anyString(), any());
    }

    @Test
    void create_shouldSendNewServiceRequestEmailToRegionCoordinatorsWithAuth() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Request with notification")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(14, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstTruck.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        var captor = ArgumentCaptor.forClass(SendNewServiceRequestEmailRequestDto.class);
        verify(amqpService).sendAfterCommit(eq(NEW_SERVICE_REQUEST_QUEUE), captor.capture());
        var requestDto = captor.getValue();

        assertThat(requestDto.getTo()).isEqualTo(coordinatorWorker.getEmail());
        assertThat(requestDto.getServiceRequestId()).isEqualTo(created.getId());
        assertThat(requestDto.getEmergency()).isFalse();
        assertThat(requestDto.getRequestTypeNames()).containsEntry(LanguageCode.EN, "TEST TYPE 1");
        assertThat(requestDto.getCompanyName()).isEqualTo(firstContactPerson.getCompany().getName());
        assertThat(requestDto.getPreferredExecutionDate()).isEqualTo(dto.getPreferredExecutionDate());
        assertThat(requestDto.getPreferredExecutionTime()).isEqualTo(dto.getPreferredExecutionTime());
        assertThat(requestDto.getUnits())
                .singleElement()
                .satisfies(unit -> {
                    assertThat(unit.getUnitType()).isEqualTo(UnitType.TRUCK.name());
                    assertThat(unit.getSerialNumber()).isEqualTo(firstTruck.getSerialNumber());
                    assertThat(unit.getModel()).isEqualTo(firstTruck.getModel().getName());
                    assertThat(unit.getLocationName()).isEqualTo(firstTruck.getLocation().getName());
                });
    }

    @Test
    void create_shouldWriteHistoryForAttachment() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Created attachment request")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(15, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstAttachment.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getUnits())
                .extracting(BaseEntity::getId)
                .containsExactly(firstAttachment.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_SERVICE_REQUEST_FOR_ATTACHMENT));
    }

    @Test
    void create_shouldIgnoreClientIdStatusAndResultComment() {
        var existingId = firstServiceRequest.getId();
        var existingIssueDescription = firstServiceRequest.getIssueDescription();
        var dto = ServiceRequestDto.builder()
                .id(existingId)
                .issueDescription("Request with server fields")
                .preferredExecutionDate(LocalDate.now().plusDays(5))
                .preferredExecutionTime(LocalTime.of(14, 0))
                .resultComment("Client result")
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(secondTruck.getId()).build())))
                .build();

        var created = serviceRequestService.create(dto);

        assertThat(created.getId()).isNotEqualTo(existingId);
        assertThat(created.getRequestStatus().getId()).isEqualTo(defaultStatus.getId());
        assertThat(created.getResultComment()).isNull();
        assertThat(serviceRequestRepository.findById(existingId))
                .get()
                .extracting(ServiceRequest::getIssueDescription)
                .isEqualTo(existingIssueDescription);
    }

    @Test
    void createEmergency_shouldCreateServiceRequestForTruck_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Emergency truck")
                .preferredExecutionDate(LocalDate.now().plusDays(1))
                .preferredExecutionTime(LocalTime.of(8, 0))
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(secondTruck.getId()).build())))
                .build();

        var created = serviceRequestService.createEmergency(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRequestType().getId()).isEqualTo(emergencyType.getId());
        assertThat(created.getRequestStatus().getId()).isEqualTo(emergencyStatus.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(secondTruck.getId()),
                eq(HistoryEntityType.TRUCK), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_TRUCK));
    }

    @Test
    void createEmergency_shouldCreateServiceRequestForAttachment_andWriteHistory() {
        var dto = ServiceRequestDto.builder()
                .issueDescription("Emergency attachment")
                .preferredExecutionDate(LocalDate.now().plusDays(1))
                .preferredExecutionTime(LocalTime.of(9, 0))
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstAttachment.getId()).build())))
                .build();

        var created = serviceRequestService.createEmergency(dto);

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.SERVICE_REQUEST), eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST));

        verify(historyService).createHistoryForNewLinkedEntity(any(), eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(created.getId()), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CREATE_EMERGENCE_SERVICE_REQUEST_FOR_ATTACHMENT));

        var captor = ArgumentCaptor.forClass(SendNewServiceRequestEmailRequestDto.class);
        verify(amqpService).sendAfterCommit(eq(NEW_SERVICE_REQUEST_QUEUE), captor.capture());

        assertThat(captor.getValue().getEmergency()).isTrue();
        assertThat(captor.getValue().getUnits())
                .extracting(ServiceRequestUnitEmailDto::getUnitType)
                .containsExactly(UnitType.ATTACHMENT.name());
    }

    @Test
    @Disabled
    void create_shouldThrowValidationException_whenUnitIsNotServiceable() {
        var nonServiceableUnit = firstTruck;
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
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstTruck.getId()).build())))
                .build();

        var updated = serviceRequestService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getIssueDescription()).isEqualTo(dto.getIssueDescription());
        assertThat(updated.getPreferredExecutionDate()).isEqualTo(dto.getPreferredExecutionDate());
        assertThat(updated.getPreferredExecutionTime()).isEqualTo(dto.getPreferredExecutionTime());
        assertThat(updated.getRequestType().getId()).isEqualTo(emergencyType.getId());
        assertThat(updated.getRequestStatus().getId()).isEqualTo(emergencyStatus.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstTruck.getId()),
                eq(HistoryEntityType.TRUCK), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST_FOR_TRUCK));
    }

    @Test
    void updateStatus_shouldUpdateStatus_andWriteHistoryForAttachment() {
        var id = secondServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build();

        var updated = serviceRequestService.updateStatus(id, dto);

        assertThat(updated.getRequestStatus().getId()).isEqualTo(closingStatus.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST));

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.UPDATE_SERVICE_REQUEST_FOR_ATTACHMENT));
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

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstTruck.getId()),
                eq(HistoryEntityType.TRUCK), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CLOSE_SERVICE_REQUEST_FOR_TRUCK));
    }

    @Test
    void update_shouldKeepCurrentStatus_whenStatusIsNotSent() {
        var id = firstServiceRequest.getId();
        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build());
        reset(chatsService);
        var dto = ServiceRequestDto.builder()
                .id(id)
                .issueDescription("Updated without status")
                .preferredExecutionDate(LocalDate.now().plusDays(7))
                .preferredExecutionTime(LocalTime.of(16, 0))
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstTruck.getId()).build())))
                .build();

        var updated = serviceRequestService.update(id, dto);

        assertThat(updated.getRequestStatus().getId()).isEqualTo(closingStatus.getId());
        verifyNoInteractions(chatsService);
    }

    @Test
    void updateStatus_shouldCloseChat_whenStatusMovesToClosingGroup() {
        var id = secondServiceRequest.getId();

        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build());

        verify(chatsService).sendServiceRequestClosed(id, true);
    }

    @Test
    void updateStatus_shouldReopenChat_whenStatusLeavesClosingGroup() {
        var id = firstServiceRequest.getId();
        serviceRequestService.close(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .resultComment("Done")
                .build());
        reset(chatsService);

        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(defaultStatus.getId()).build())
                .build());

        verify(chatsService).sendServiceRequestClosed(id, false);
    }

    @Test
    void update_shouldReopenChat_whenStatusLeavesClosingGroup() {
        var id = firstServiceRequest.getId();
        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build());
        reset(chatsService);
        var dto = ServiceRequestDto.builder()
                .id(id)
                .issueDescription("Reopened")
                .requestType(ServiceRequestTypeDto.builder().id(regularType.getId()).build())
                .requestStatus(ServiceRequestStatusDto.builder().id(emergencyStatus.getId()).build())
                .units(new ArrayList<>(List.of(UnitBaseInfoDto.builder().id(firstTruck.getId()).build())))
                .build();

        serviceRequestService.update(id, dto);

        verify(chatsService).sendServiceRequestClosed(id, false);
    }

    @Test
    void updateStatus_shouldNotSendChatEvent_whenClosedStateDoesNotChange() {
        var id = firstServiceRequest.getId();

        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(emergencyStatus.getId()).build())
                .build());

        verifyNoInteractions(chatsService);
    }

    @Test
    void findAllUsersRelatedToServiceRequest_shouldMarkClosed_whenStatusIsClosing() {
        var id = firstServiceRequest.getId();
        serviceRequestService.updateStatus(id, ServiceRequestDto.builder()
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .build());

        assertThat(serviceRequestService.findAllUsersRelatedToServiceRequest(id).isClosed()).isTrue();
        assertThat(serviceRequestService.findAllUsersRelatedToServiceRequest(secondServiceRequest.getId()).isClosed())
                .isFalse();
    }

    @Test
    void close_shouldWriteHistoryForAttachment() {
        var id = secondServiceRequest.getId();
        var dto = ServiceRequestDto.builder()
                .id(id)
                .requestStatus(ServiceRequestStatusDto.builder().id(closingStatus.getId()).build())
                .resultComment("Closed attachment")
                .build();

        serviceRequestService.close(id, dto);

        verify(historyService).createHistoryForUpdatedLinkedEntity(any(), any(), eq(firstAttachment.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(id), eq(HistoryEntityType.SERVICE_REQUEST),
                eq(HistoryAction.CLOSE_SERVICE_REQUEST_FOR_ATTACHMENT));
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
