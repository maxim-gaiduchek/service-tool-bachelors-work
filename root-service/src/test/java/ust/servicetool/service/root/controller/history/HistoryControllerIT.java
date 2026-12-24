package ust.servicetool.service.root.controller.history;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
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
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class HistoryControllerIT extends AbstractIntegrationTest {

    private static final String URL = "/root/history";
    private static final String CONTEXT_PATH = "/root";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    @Autowired
    private ServiceRequestTypeRepository serviceRequestTypeRepository;
    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private EntityManager entityManager;

    private Worker admin;
    private Worker manager;
    private Worker coordinator;
    private Worker foreignCoordinator;
    private ContactPerson contactPerson;
    private ContactPerson foreignContactPerson;
    private Map<HistoryEntityType, Long> entityIds;

    @BeforeEach
    void setUp() {
        var region = regionRepository.save(createTestRegion(1, false));
        var company = companyRepository.save(createTestCompany(1, false));
        var foreignCompany = companyRepository.save(createTestCompany(2, false));
        var location = locationRepository.save(createTestLocation(1, false, region, company));
        var manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        var equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        var model = modelRepository.save(createTestModel(1, manufacturer, false));
        var truck = truckRepository.save(createTestTruck(1, model, equipmentType, location, false));

        admin = saveWorker(1, Role.ROLE_ADMIN);
        manager = saveWorker(2, Role.ROLE_SERVICE_MANAGER);
        coordinator = workerRepository.save(createTestWorker(3, new ArrayList<>(List.of(region))));
        foreignCoordinator = workerRepository.save(createTestWorker(4, new ArrayList<>()));
        contactPerson = contactPersonRepository.save(
                createTestContactPerson(5, company, new ArrayList<>(List.of(location))));
        foreignContactPerson = contactPersonRepository.save(
                createTestContactPerson(6, foreignCompany, new ArrayList<>()));

        var requestType = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, false));
        var requestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        var serviceRequest = serviceRequestRepository.save(createTestServiceRequest(1, "Issue", LocalDate.now(),
                LocalTime.NOON, null, requestType, requestStatus, List.of(truck), contactPerson));
        var contract = contractRepository.save(
                createTestContract(1, UnitOwnershipType.SALE, LocalDate.now(), null, company));

        entityIds = Map.of(
                HistoryEntityType.TRUCK, truck.getId(),
                HistoryEntityType.SERVICE_REQUEST, serviceRequest.getId(),
                HistoryEntityType.CONTRACT, contract.getId(),
                HistoryEntityType.COMPANY, company.getId(),
                HistoryEntityType.LOCATION, location.getId(),
                HistoryEntityType.REGION, region.getId(),
                HistoryEntityType.WORKER, coordinator.getId(),
                HistoryEntityType.CONTACT_PERSON, contactPerson.getId()
        );

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void find_shouldAllowRequestWithoutEntityOnlyToAdminAndManager() throws Exception {
        expectStatuses(() -> get(URL), List.of(admin, manager),
                List.of(coordinator, foreignCoordinator, contactPerson, foreignContactPerson));
        expectStatuses(() -> get(URL).param("createdByUserIds", coordinator.getId().toString()), List.of(admin, manager),
                List.of(coordinator, contactPerson));
        expectStatuses(() -> get(URL).param("linkedEntityIds", entityIds.get(HistoryEntityType.TRUCK).toString())
                        .param("linkedEntityTypes", HistoryEntityType.TRUCK.name()),
                List.of(admin, manager), List.of(coordinator, contactPerson));
    }

    @Test
    void find_shouldAllowUnitHistoryOnlyToWorkersWithAccess() throws Exception {
        expectStatuses(() -> entityRequest(HistoryEntityType.TRUCK), List.of(admin, manager, coordinator),
                List.of(foreignCoordinator, contactPerson, foreignContactPerson));
    }

    @Test
    void find_shouldAllowServiceRequestHistoryToContactPersonOfRequest() throws Exception {
        expectStatuses(() -> entityRequest(HistoryEntityType.SERVICE_REQUEST),
                List.of(admin, manager, coordinator, contactPerson),
                List.of(foreignCoordinator, foreignContactPerson));
    }

    @Test
    void find_shouldAllowContractCompanyLocationRegionHistoryOnlyToWorkersWithAccess() throws Exception {
        expectStatuses(() -> entityRequest(HistoryEntityType.CONTRACT), List.of(admin, manager, coordinator),
                List.of(foreignCoordinator, contactPerson, foreignContactPerson));
        expectStatuses(() -> entityRequest(HistoryEntityType.COMPANY), List.of(admin, manager, coordinator),
                List.of(foreignCoordinator, contactPerson, foreignContactPerson));
        expectStatuses(() -> entityRequest(HistoryEntityType.LOCATION), List.of(admin, manager, coordinator),
                List.of(foreignCoordinator, contactPerson, foreignContactPerson));
        expectStatuses(() -> entityRequest(HistoryEntityType.REGION), List.of(admin, manager, coordinator),
                List.of(foreignCoordinator, contactPerson, foreignContactPerson));
    }

    @Test
    void find_shouldAllowUserHistoryOnlyToAdminAndManager() throws Exception {
        expectStatuses(() -> entityRequest(HistoryEntityType.WORKER), List.of(admin, manager),
                List.of(coordinator, foreignCoordinator, contactPerson));
        expectStatuses(() -> entityRequest(HistoryEntityType.CONTACT_PERSON), List.of(admin, manager),
                List.of(coordinator, contactPerson));
    }

    @Test
    void find_shouldForbidSeveralEntityTypesToNotUnrestrictedRoles() throws Exception {
        expectStatuses(() -> entityRequest(HistoryEntityType.TRUCK)
                        .param("entityTypes", HistoryEntityType.ATTACHMENT.name()), List.of(admin), List.of(coordinator, contactPerson));
    }

    private MockHttpServletRequestBuilder entityRequest(HistoryEntityType entityType) {
        return get(URL)
                .param("entityIds", entityIds.get(entityType).toString())
                .param("entityTypes", entityType.name());
    }

    private void expectStatuses(Supplier<MockHttpServletRequestBuilder> request, List<User> allowedUsers,
                                List<User> forbiddenUsers) throws Exception {
        for (var user : allowedUsers) {
            mockMvc.perform(as(user, request.get()))
                    .andExpect(status().isOk());
        }
        for (var user : forbiddenUsers) {
            mockMvc.perform(as(user, request.get()))
                    .andExpect(status().isForbidden());
        }
    }

    private Worker saveWorker(int index, Role role) {
        var worker = createTestWorker(index, new ArrayList<>());
        worker.setRoles(new HashSet<>(Set.of(role)));
        worker.setCurrentRole(role);
        return workerRepository.save(worker);
    }

    private MockHttpServletRequestBuilder as(User user, MockHttpServletRequestBuilder requestBuilder) {
        var jwtAuthentication = JwtAuthentication.builder()
                .authenticated(true)
                .userId(user.getId())
                .login("test-login")
                .roles(Set.copyOf(user.getRoles()))
                .build();
        return requestBuilder
                .contextPath(CONTEXT_PATH)
                .with(authentication(jwtAuthentication));
    }
}
