package ust.servicetool.service.root.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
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
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.UserTestData.createTestUser;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

public abstract class AbstractSearchIntegrationTest extends AbstractIntegrationTest {

    protected static final String CONTEXT_PATH = "/root";
    protected static final String SORT_BY = "sortBy";
    protected static final String SORT_DIRECTION = "sortDirection";
    protected static final String ASC = "ASC";
    protected static final String DESC = "DESC";
    protected static final String ALL_DELETED_STATES = "";

    private static final String TRUNCATE_TABLES = "TRUNCATE TABLE history, custom_field, service_request, unit, "
                                                  + "contract, location, region, company, ust_user, model, manufacturer, "
                                                  + "equipment_type, service_request_status, service_request_type "
                                                  + "CASCADE";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected EntityManager entityManager;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private ContractRepository contractRepository;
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
    private ServiceRequestTypeRepository serviceRequestTypeRepository;
    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    protected Region regionA;
    protected Region regionB;
    protected Region deletedRegion;
    protected Company companyA;
    protected Company companyB;
    protected Company deletedCompany;
    protected Location location1;
    protected Location location2;
    protected Location location3;
    protected Location deletedLocation;
    protected Manufacturer truckManufacturer1;
    protected Manufacturer truckManufacturer2;
    protected Manufacturer attachmentManufacturer1;
    protected Manufacturer attachmentManufacturer2;
    protected Manufacturer deletedManufacturer;
    protected Model truckModel1;
    protected Model truckModel2;
    protected Model truckModel3;
    protected Model attachmentModel1;
    protected Model attachmentModel2;
    protected Model deletedModel;
    protected EquipmentType truckEquipmentType1;
    protected EquipmentType truckEquipmentType2;
    protected EquipmentType attachmentEquipmentType1;
    protected EquipmentType attachmentEquipmentType2;
    protected EquipmentType deletedEquipmentType;
    protected Contract contract1;
    protected Contract contract2;
    protected Truck truck1;
    protected Truck truck2;
    protected Truck truck3;
    protected Truck deletedTruck;
    protected Attachment attachment1;
    protected Attachment attachment2;
    protected Attachment deletedAttachment;
    protected Worker admin;
    protected Worker manager;
    protected Worker coordinatorA;
    protected Worker coordinatorB;
    protected Worker deletedWorker;
    protected ContactPerson contactPersonA;
    protected ContactPerson contactPersonB;
    protected ContactPerson contactPersonA3;
    protected ContactPerson deletedContactPerson;
    protected User userWithoutRole;
    protected ServiceRequestType requestType1;
    protected ServiceRequestType requestType2;
    protected ServiceRequestType deletedRequestType;
    protected ServiceRequestStatus requestStatus1;
    protected ServiceRequestStatus requestStatus2;
    protected ServiceRequestStatus deletedRequestStatus;
    protected ServiceRequest serviceRequest1;
    protected ServiceRequest serviceRequest2;
    protected ServiceRequest serviceRequest3;

    @BeforeEach
    void setUpSearchData() {
        entityManager.createNativeQuery(TRUNCATE_TABLES).executeUpdate();

        regionA = regionRepository.save(createTestRegion(2, false));
        regionB = regionRepository.save(createTestRegion(1, false));
        deletedRegion = regionRepository.save(createTestRegion(3, true));

        companyA = companyRepository.save(createTestCompany(2, "22222222", false));
        companyB = companyRepository.save(createTestCompany(1, "11111111", false));
        deletedCompany = companyRepository.save(createTestCompany(3, "33333333", true));

        location1 = locationRepository.save(createTestLocation(3, false, regionA, companyA));
        location2 = locationRepository.save(createTestLocation(2, false, regionB, companyB));
        location3 = locationRepository.save(createTestLocation(1, false, regionB, companyA));
        deletedLocation = locationRepository.save(createTestLocation(4, true, regionB, companyB));

        truckManufacturer1 = manufacturerRepository.save(createTestManufacturer(2, UnitType.TRUCK, false));
        truckManufacturer2 = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        attachmentManufacturer1 = manufacturerRepository.save(createTestManufacturer(4, UnitType.ATTACHMENT, false));
        attachmentManufacturer2 = manufacturerRepository.save(createTestManufacturer(3, UnitType.ATTACHMENT, false));
        deletedManufacturer = manufacturerRepository.save(createTestManufacturer(5, UnitType.TRUCK, true));
        truckModel1 = modelRepository.save(createTestModel(3, truckManufacturer1, false));
        truckModel2 = modelRepository.save(createTestModel(2, truckManufacturer2, false));
        truckModel3 = modelRepository.save(createTestModel(1, truckManufacturer1, false));
        attachmentModel1 = modelRepository.save(createTestModel(5, attachmentManufacturer1, false));
        attachmentModel2 = modelRepository.save(createTestModel(4, attachmentManufacturer2, false));
        deletedModel = modelRepository.save(createTestModel(6, truckManufacturer2, true));

        truckEquipmentType1 = equipmentTypeRepository.save(createTestEquipmentType(2, UnitType.TRUCK, false));
        truckEquipmentType2 = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        attachmentEquipmentType1 = equipmentTypeRepository.save(
                createTestEquipmentType(4, UnitType.ATTACHMENT, false));
        attachmentEquipmentType2 = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.ATTACHMENT, false));
        deletedEquipmentType = equipmentTypeRepository.save(createTestEquipmentType(5, UnitType.TRUCK, true));

        contract1 = contractRepository.save(createTestContract(2, UnitOwnershipType.SALE,
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31), companyA));
        contract2 = contractRepository.save(createTestContract(1, UnitOwnershipType.RENTAL,
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 6, 30), companyB));

        attachment1 = attachmentRepository.save(createTestAttachment(2, "ATTACHMENT-2", attachmentModel1,
                attachmentEquipmentType1, location1, contract1, false));
        attachment2 = attachmentRepository.save(createTestAttachment(1, "ATTACHMENT-1", attachmentModel2,
                attachmentEquipmentType2, location2, null, false));
        deletedAttachment = attachmentRepository.save(createTestAttachment(3, "ATTACHMENT-3",
                attachmentModel1, attachmentEquipmentType1, location1, null, true));

        truck1 = createTestTruck(3, "TRUCK-3", truckModel1, truckEquipmentType1, location1, contract1, false);
        truck1.getAttachments().add(attachment1);
        truck1 = truckRepository.save(truck1);
        truck2 = createTestTruck(2, "TRUCK-2", truckModel2, truckEquipmentType2, location2, contract2, false);
        truck2.getAttachments().add(attachment2);
        truck2 = truckRepository.save(truck2);
        truck3 = truckRepository.save(createTestTruck(1, "TRUCK-1", truckModel3, truckEquipmentType2,
                location3, null, false));
        deletedTruck = truckRepository.save(createTestTruck(4, "TRUCK-4", truckModel1, truckEquipmentType1,
                location1, null, true));

        admin = saveWorker(4, Role.ROLE_ADMIN, List.of());
        manager = saveWorker(3, Role.ROLE_SERVICE_MANAGER, List.of());
        coordinatorA = saveWorker(2, Role.ROLE_SERVICE_COORDINATOR, List.of(regionA));
        coordinatorB = saveWorker(1, Role.ROLE_SERVICE_COORDINATOR, List.of(regionB));
        var deletedCoordinator = createTestWorker(5, new ArrayList<>(List.of(regionA)));
        deletedCoordinator.setDeleted(true);
        deletedWorker = workerRepository.save(deletedCoordinator);

        contactPersonA = contactPersonRepository.save(
                createTestContactPerson(7, companyA, new ArrayList<>(List.of(location1))));
        contactPersonB = contactPersonRepository.save(
                createTestContactPerson(6, companyB, new ArrayList<>(List.of(location2))));
        contactPersonA3 = contactPersonRepository.save(
                createTestContactPerson(5, companyA, new ArrayList<>(List.of(location3))));
        var deletedContact = createTestContactPerson(8, companyA, new ArrayList<>(List.of(location1)));
        deletedContact.setDeleted(true);
        deletedContactPerson = contactPersonRepository.save(deletedContact);
        userWithoutRole = userRepository.save(createTestUser(9, null, Role.ROLE_SERVICE_COORDINATOR));

        requestType1 = serviceRequestTypeRepository.save(createTestServiceRequestType(2, false, false));
        requestType2 = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, false));
        deletedRequestType = serviceRequestTypeRepository.save(createTestServiceRequestType(3, true, false));
        requestStatus1 = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(2, ServiceRequestStatusGroup.SUCCESSFUL, false, false, false));
        requestStatus2 = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        deletedRequestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(3, ServiceRequestStatusGroup.IN_PROGRESS, true, false, false));

        serviceRequest1 = serviceRequestRepository.save(createTestServiceRequest(1, "Issue 1",
                LocalDate.of(2026, 5, 1), LocalTime.of(15, 0), null, requestType1, requestStatus1,
                List.of(truck1, attachment1), contactPersonA));
        serviceRequest2 = serviceRequestRepository.save(createTestServiceRequest(2, "Issue 2",
                LocalDate.of(2026, 4, 1), LocalTime.of(12, 0), null, requestType2, requestStatus2,
                List.of(truck2), contactPersonB));
        serviceRequest3 = serviceRequestRepository.save(createTestServiceRequest(3, "Issue 3",
                LocalDate.of(2026, 3, 1), LocalTime.of(9, 0), null, requestType1, requestStatus2,
                List.of(truck3), contactPersonA3));

        entityManager.flush();
        entityManager.clear();
    }

    protected abstract String searchUrl();

    protected abstract String itemsPath();

    protected List<Long> searchIds(User user, String... parameters) throws Exception {
        var content = search(user, status().isOk(), parameters);
        List<Number> ids = JsonPath.read(content, itemsPath() + "[*].id");
        return ids.stream()
                .map(Number::longValue)
                .toList();
    }

    protected String search(User user, ResultMatcher expectedStatus, String... parameters) throws Exception {
        var request = withParameters(get(searchUrl()).contextPath(CONTEXT_PATH), parameters);
        if (user != null) {
            request = as(user, request);
        }
        return mockMvc.perform(request)
                .andExpect(expectedStatus)
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    protected void assertSortOrder(User user, String sortBy, List<Long> expectedAscendingIds,
                                   String... parameters) throws Exception {
        var ascendingIds = searchIds(user, concat(parameters, SORT_BY, sortBy, SORT_DIRECTION, ASC));
        var descendingIds = searchIds(user, concat(parameters, SORT_BY, sortBy, SORT_DIRECTION, DESC));

        assertThat(ascendingIds).as("sortBy=%s ASC", sortBy).containsExactlyElementsOf(expectedAscendingIds);
        assertThat(descendingIds).as("sortBy=%s DESC", sortBy)
                .containsExactlyElementsOf(expectedAscendingIds.reversed());
    }

    protected static List<Long> ids(BaseEntity... entities) {
        return Arrays.stream(entities)
                .map(BaseEntity::getId)
                .toList();
    }

    protected static String idParameter(BaseEntity... entities) {
        return String.join(",", ids(entities).stream().map(String::valueOf).toList());
    }

    protected static String[] concat(String[] first, String... second) {
        var result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    protected MockHttpServletRequestBuilder as(User user, MockHttpServletRequestBuilder requestBuilder) {
        var jwtAuthentication = JwtAuthentication.builder()
                .authenticated(true)
                .userId(user.getId())
                .login("test-login-" + user.getId())
                .roles(Set.copyOf(user.getRoles()))
                .build();
        return requestBuilder.with(authentication(jwtAuthentication));
    }

    private static MockHttpServletRequestBuilder withParameters(MockHttpServletRequestBuilder requestBuilder,
                                                                String... parameters) {
        for (var i = 0; i + 1 < parameters.length; i += 2) {
            requestBuilder.param(parameters[i], parameters[i + 1]);
        }
        return requestBuilder;
    }

    private Worker saveWorker(int index, Role role, List<Region> regions) {
        var worker = createTestWorker(index, new ArrayList<>(regions));
        worker.setRoles(new HashSet<>(Set.of(role)));
        worker.setCurrentRole(role);
        return workerRepository.save(worker);
    }
}
