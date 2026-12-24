package ust.servicetool.service.root.controller.customfield;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.repository.CustomFieldRepository;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.Unit;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.service.SecurityService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.customfield.CustomFieldEntityType.SERVICE_REQUEST;
import static ust.servicetool.service.root.domain.customfield.CustomFieldEntityType.UNIT;
import static ust.servicetool.service.root.domain.customfield.datafactory.CustomFieldTestData.createTestCustomField;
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

class CustomFieldControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/root";
    private static final String ALL_ROLES_JSON = """
            ["ROLE_ADMIN", "ROLE_SERVICE_COORDINATOR", "ROLE_SERVICE_MANAGER", "ROLE_COMPANY_CONTACT_PERSON"]""";
    private static final String VALID_BODY = """
            {
              "customFields": [
                {"key": "Key", "value": "Value", "visibleRoles": ["ROLE_ADMIN", "ROLE_SERVICE_COORDINATOR",
                  "ROLE_SERVICE_MANAGER"]}
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CustomFieldRepository customFieldRepository;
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
    private AttachmentRepository attachmentRepository;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private SecurityService securityService;

    private Truck truck;
    private Attachment attachment;
    private ServiceRequestType requestType;
    private Worker admin;
    private Worker manager;
    private Worker coordinator;
    private Worker foreignCoordinator;
    private ContactPerson contactPerson;
    private ContactPerson foreignContactPerson;
    private Map<CustomFieldEntityType, Long> entityIds;

    @BeforeEach
    void setUp() {
        customFieldRepository.deleteAll();

        var region = regionRepository.save(createTestRegion(1, false));
        var company = companyRepository.save(createTestCompany(1, false));
        var foreignCompany = companyRepository.save(createTestCompany(2, false));
        var location = locationRepository.save(createTestLocation(1, false, region, company));
        var manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        var equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));

        var model = modelRepository.save(createTestModel(1, manufacturer, false));
        truck = truckRepository.save(createTestTruck(1, model, equipmentType, location, false));

        var attachmentManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.ATTACHMENT, false));
        var attachmentModel = modelRepository.save(createTestModel(2, attachmentManufacturer, false));
        var attachmentEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.ATTACHMENT, false));
        attachment = attachmentRepository.save(
                createTestAttachment(2, attachmentModel, attachmentEquipmentType, location, false));

        admin = saveWorker(1, Role.ROLE_ADMIN);
        manager = saveWorker(2, Role.ROLE_SERVICE_MANAGER);
        coordinator = workerRepository.save(createTestWorker(3, new ArrayList<>(List.of(region))));
        foreignCoordinator = workerRepository.save(createTestWorker(4, new ArrayList<>()));
        contactPerson = contactPersonRepository.save(
                createTestContactPerson(5, company, new ArrayList<>(List.of(location))));
        foreignContactPerson = contactPersonRepository.save(
                createTestContactPerson(6, foreignCompany, new ArrayList<>()));

        requestType = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, false));
        serviceRequestTypeRepository.save(createTestServiceRequestType(2, false, true));
        serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(2, ServiceRequestStatusGroup.PENDING, false, false, true));
        var requestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        var serviceRequest = serviceRequestRepository.save(createTestServiceRequest(1, "Issue", LocalDate.now(),
                LocalTime.NOON, null, requestType, requestStatus, List.of(truck), contactPerson));

        var contract = contractRepository.save(
                createTestContract(1, UnitOwnershipType.SALE, LocalDate.now(), null, company));

        entityIds = Map.of(
                CustomFieldEntityType.COMPANY, company.getId(),
                CustomFieldEntityType.CONTRACT, contract.getId(),
                CustomFieldEntityType.REGION, region.getId(),
                CustomFieldEntityType.LOCATION, location.getId(),
                CustomFieldEntityType.USER, contactPerson.getId(),
                UNIT, truck.getId(),
                SERVICE_REQUEST, serviceRequest.getId()
        );

        entityManager.flush();
        entityManager.clear();
    }

    @ParameterizedTest
    @EnumSource(CustomFieldEntityType.class)
    void findAll_shouldBeAllowedOnlyWithAccessToEntity(CustomFieldEntityType entityType) throws Exception {
        var allowedUsers = new ArrayList<User>(List.of(admin, manager, coordinator, contactPerson));
        var forbiddenUsers = new ArrayList<User>(List.of(foreignContactPerson));
        if (CustomFieldEntityType.USER.equals(entityType)) {
            allowedUsers.add(foreignCoordinator);
        } else {
            forbiddenUsers.add(foreignCoordinator);
        }

        for (var user : allowedUsers) {
            mockMvc.perform(as(user, get(url(entityType))))
                    .andExpect(status().isOk());
        }
        for (var user : forbiddenUsers) {
            mockMvc.perform(as(user, get(url(entityType))))
                    .andExpect(status().isForbidden());
        }
    }

    @ParameterizedTest
    @EnumSource(CustomFieldEntityType.class)
    void update_shouldBeAllowedOnlyForRolesThatManageEntity(CustomFieldEntityType entityType) throws Exception {
        var allowedUsers = switch (entityType) {
            case COMPANY, CONTRACT, USER -> List.of(admin, manager);
            case REGION, LOCATION -> List.of(admin);
            case UNIT, SERVICE_REQUEST -> List.of(admin, coordinator);
        };

        for (var user : List.of(admin, manager, coordinator, foreignCoordinator, contactPerson,
                foreignContactPerson)) {
            mockMvc.perform(as(user, putBody(url(entityType), VALID_BODY)))
                    .andExpect(allowedUsers.contains(user) ? status().isOk() : status().isForbidden());
        }
        entityManager.flush();

        assertThat(customFieldRepository.findAll()).hasSize(1);
    }

    @Test
    void findAll_shouldReturnBadRequest_whenEntityTypeIsUnknown() throws Exception {
        mockMvc.perform(as(admin, get(CONTEXT_PATH + "/custom-fields/UNKNOWN/1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("API-VLD-003"));
    }

    @ParameterizedTest
    @EnumSource(CustomFieldEntityType.class)
    void findAll_shouldReturnNotFound_whenEntityDoesNotExist(CustomFieldEntityType entityType) throws Exception {
        mockMvc.perform(as(admin, get(CONTEXT_PATH + "/custom-fields/" + entityType + "/" + Long.MAX_VALUE)))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAll_shouldReturnToClientOnlyOpenCustomFieldsWithoutVisibleRoles() throws Exception {
        customFieldRepository.save(createTestCustomField(1, UNIT, truck.getId(), EnumSet.allOf(Role.class)));
        customFieldRepository.save(createTestCustomField(2, UNIT, truck.getId(), Role.WORKER_ROLES));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(as(contactPerson, get(truckUrl())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].value").value("TEST VALUE 1"))
                .andExpect(jsonPath("$[0].visibleRoles").isEmpty());
        mockMvc.perform(as(coordinator, get(truckUrl())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].visibleRoles.length()").value(4));
    }

    @Test
    void update_shouldReturnForbidden_whenCurrentRoleIsEmpty() throws Exception {
        workerRepository.findById(coordinator.getId()).orElseThrow().setCurrentRole(null);

        mockMvc.perform(as(coordinator, putBody(truckUrl(), VALID_BODY)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ROOT-CSTF-004"));
        mockMvc.perform(as(coordinator, get(truckUrl())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        entityManager.clear();
    }

    @Test
    void update_shouldReturnFieldErrors_whenCustomFieldIsInvalid() throws Exception {
        var body = """
                {
                  "customFields": [
                    {"key": "Key", "value": "Value", "visibleRoles": ["ROLE_ADMIN"]},
                    {"key": " ", "value": "%s", "visibleRoles": []}
                  ]
                }
                """.formatted("v".repeat(1024));

        mockMvc.perform(as(admin, putBody(truckUrl(), body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("API-VLD-001"))
                .andExpect(jsonPath("$.errors['customFields[1].key']").exists())
                .andExpect(jsonPath("$.errors['customFields[1].value']").exists())
                .andExpect(jsonPath("$.errors['customFields[1].visibleRoles']").exists());
    }

    @Test
    void update_shouldReturnBadRequest_whenBodyHasNoCustomFieldsOrKeyIsTooLong() throws Exception {
        var longKeyBody = """
                {"customFields": [{"key": "%s", "value": "Value", "visibleRoles": ["ROLE_ADMIN"]}]}
                """.formatted("k".repeat(256));

        for (var body : List.of("{}", "{\"customFields\": [null]}", longKeyBody)) {
            mockMvc.perform(as(admin, putBody(truckUrl(), body)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void update_shouldAcceptMaximumLengths() throws Exception {
        var body = """
                {"customFields": [{"key": "%s", "value": "%s", "visibleRoles": ["ROLE_ADMIN"]}]}
                """.formatted("k".repeat(255), "v".repeat(1023));

        mockMvc.perform(as(admin, putBody(truckUrl(), body)))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        assertThat(customFieldRepository.findAll())
                .singleElement()
                .extracting(CustomField::getValue)
                .isEqualTo("v".repeat(1023));
    }

    @Test
    void update_shouldNotRevealHiddenCustomField() throws Exception {
        var hidden = customFieldRepository.save(
                createTestCustomField(1, UNIT, truck.getId(), Set.of(Role.ROLE_SERVICE_MANAGER)));
        entityManager.flush();
        entityManager.clear();
        var body = """
                {"customFields": [{"id": %d, "key": "Key", "value": "Value", "visibleRoles": ["ROLE_ADMIN"]}]}
                """.formatted(hidden.getId());

        mockMvc.perform(as(admin, putBody(truckUrl(), body)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ROOT-CSTF-001"))
                .andExpect(jsonPath("$.params.length()").value(1))
                .andExpect(jsonPath("$.params[0].value").value(hidden.getId().toString()));
    }

    @ParameterizedTest
    @EnumSource(EntityEndpoint.class)
    void createEntity_shouldSaveCustomFieldsInSameRequest(EntityEndpoint endpoint) throws Exception {
        var customFields = """
                [
                  {"key": "First", "value": "1", "visibleRoles": %1$s},
                  {"key": "Second", "value": "2", "visibleRoles": %1$s}
                ]
                """.formatted(ALL_ROLES_JSON);

        mockMvc.perform(as(endpointCreator(endpoint), postBody(endpoint.url, entityBody(endpoint, customFields))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customFields").doesNotExist());
        entityManager.flush();
        entityManager.clear();

        var saved = customFieldRepository.findAll();
        assertThat(saved)
                .extracting(CustomField::getKey, CustomField::getValue, CustomField::getEntityType)
                .containsExactlyInAnyOrder(
                        tuple("First", "1", endpoint.entityType),
                        tuple("Second", "2", endpoint.entityType));
        assertThat(saved)
                .extracting(CustomField::getEntityId)
                .doesNotContain(entityId(endpoint))
                .doesNotContainNull();
        assertThat(findCustomFieldsHistoryCount()).isOne();
    }

    @ParameterizedTest
    @EnumSource(EntityEndpoint.class)
    void createEntity_shouldNotSaveCustomFields_whenTheyAreNotSpecified(EntityEndpoint endpoint) throws Exception {
        mockMvc.perform(as(endpointCreator(endpoint), postBody(endpoint.url, entityBody(endpoint, "null"))))
                .andExpect(status().isOk());
        entityManager.flush();

        assertThat(customFieldRepository.findAll()).isEmpty();
        assertThat(findCustomFieldsHistoryCount()).isZero();
    }

    @ParameterizedTest
    @EnumSource(EntityEndpoint.class)
    void createEntity_shouldReturnFieldErrors_whenCustomFieldIsInvalid(EntityEndpoint endpoint) throws Exception {
        var customFields = "[{\"key\": \" \", \"value\": \"1\", \"visibleRoles\": []}]";

        mockMvc.perform(as(endpointCreator(endpoint), postBody(endpoint.url, entityBody(endpoint, customFields))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("API-VLD-001"))
                .andExpect(jsonPath("$.errors['customFields[0].key']").exists())
                .andExpect(jsonPath("$.errors['customFields[0].visibleRoles']").exists());
    }

    @ParameterizedTest
    @EnumSource(value = EntityEndpoint.class, names = "EMERGENCY_SERVICE_REQUEST", mode = EnumSource.Mode.EXCLUDE)
    void updateEntity_shouldUpdateCustomFieldsInSameRequest(EntityEndpoint endpoint) throws Exception {
        var entityId = entityId(endpoint);
        var kept = customFieldRepository.save(
                createTestCustomField(1, endpoint.entityType, entityId, EnumSet.allOf(Role.class)));
        customFieldRepository.save(createTestCustomField(2, endpoint.entityType, entityId, Role.WORKER_ROLES));
        customFieldRepository.save(createTestCustomField(3, endpoint.entityType, entityId,
                Set.of(Role.ROLE_SERVICE_MANAGER)));
        entityManager.flush();
        entityManager.clear();
        var customFields = """
                [
                  {"id": %d, "key": "Changed", "value": "1", "visibleRoles": %2$s},
                  {"key": "Added", "value": "2", "visibleRoles": %2$s}
                ]
                """.replace("%d", "%1$d").formatted(kept.getId(), ALL_ROLES_JSON);

        mockMvc.perform(as(admin, putBody(endpoint.url + "/" + entityId, entityBody(endpoint, customFields))))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        assertThat(customFieldRepository
                .findAllByEntityTypeAndEntityIdOrderBySortOrderAscIdAsc(endpoint.entityType, entityId))
                .extracting(CustomField::getKey)
                .containsExactly("Changed", "TEST KEY 3", "Added");
        assertThat(findCustomFieldsHistoryCount()).isOne();
    }

    @ParameterizedTest
    @EnumSource(value = EntityEndpoint.class, names = "EMERGENCY_SERVICE_REQUEST", mode = EnumSource.Mode.EXCLUDE)
    void updateEntity_shouldNotChangeCustomFields_whenTheyAreNotSpecified(EntityEndpoint endpoint) throws Exception {
        var entityId = entityId(endpoint);
        customFieldRepository.save(createTestCustomField(1, endpoint.entityType, entityId, Role.WORKER_ROLES));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(as(admin, putBody(endpoint.url + "/" + entityId, entityBody(endpoint, "null"))))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        assertThat(customFieldRepository.findAll())
                .extracting(CustomField::getKey)
                .containsExactly("TEST KEY 1");
        assertThat(findCustomFieldsHistoryCount()).isZero();
    }

    @Test
    void updateEntity_shouldReturnNotFound_whenCustomFieldIsHidden() throws Exception {
        var hidden = customFieldRepository.save(
                createTestCustomField(1, UNIT, truck.getId(), Set.of(Role.ROLE_SERVICE_MANAGER)));
        entityManager.flush();
        entityManager.clear();
        var customFields = """
                [{"id": %d, "key": "Key", "value": "Value", "visibleRoles": ["ROLE_ADMIN"]}]
                """.formatted(hidden.getId());

        mockMvc.perform(as(admin, putBody(EntityEndpoint.TRUCK.url + "/" + truck.getId(),
                        entityBody(EntityEndpoint.TRUCK, customFields))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ROOT-CSTF-001"));
    }

    @ParameterizedTest
    @EnumSource(value = EntityEndpoint.class, names = {"SERVICE_REQUEST", "EMERGENCY_SERVICE_REQUEST"})
    void createServiceRequest_shouldShowCustomFieldsToAllRoles_whenClientHidesThem(EntityEndpoint endpoint)
            throws Exception {
        var customFields = """
                [{"key": "Key", "value": "Value", "visibleRoles": ["ROLE_COMPANY_CONTACT_PERSON"]}]
                """;

        mockMvc.perform(as(contactPerson, postBody(endpoint.url, entityBody(endpoint, customFields))))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        assertThat(customFieldRepository.findAll())
                .singleElement()
                .extracting(CustomField::getVisibleRoles)
                .isEqualTo(EnumSet.allOf(Role.class));
    }

    private User endpointCreator(EntityEndpoint endpoint) {
        return SERVICE_REQUEST.equals(endpoint.entityType) ? contactPerson : admin;
    }

    private Long entityId(EntityEndpoint endpoint) {
        return switch (endpoint) {
            case ATTACHMENT -> attachment.getId();
            case WORKER -> coordinator.getId();
            default -> entityIds.get(endpoint.entityType);
        };
    }

    private String entityBody(EntityEndpoint endpoint, String customFields) {
        var companyId = entityIds.get(CustomFieldEntityType.COMPANY);
        var regionId = entityIds.get(CustomFieldEntityType.REGION);
        var locationId = entityIds.get(CustomFieldEntityType.LOCATION);
        var fields = switch (endpoint) {
            case COMPANY -> "\"name\": \"New\", \"address\": \"Address\"";
            case CONTRACT -> """
                    "contractNumber": "NEW-1", "ownershipType": "SALE", "contractStartDate": "2026-01-01",
                    "company": {"id": %d}""".formatted(companyId);
            case REGION -> "\"name\": \"New\"";
            case LOCATION -> """
                    "name": "New", "region": {"id": %d}, "company": {"id": %d}""".formatted(regionId, companyId);
            case TRUCK -> unitFields(truck, locationId);
            case ATTACHMENT -> unitFields(attachment, locationId);
            case WORKER -> userFields("coordinator.new", coordinator, endpoint) + """
                    , "roles": ["ROLE_SERVICE_COORDINATOR"], "regions": [{"id": %d}]""".formatted(regionId);
            case CONTACT_PERSON -> userFields("client.new", contactPerson, endpoint) + """
                    , "company": {"id": %d}""".formatted(companyId);
            case SERVICE_REQUEST -> """
                    "issueDescription": "New", "requestType": {"id": %d}, "units": [{"id": %d}]"""
                    .formatted(requestType.getId(), truck.getId());
            case EMERGENCY_SERVICE_REQUEST -> "\"units\": [{\"id\": %d}]".formatted(truck.getId());
        };
        return "{%s, \"customFields\": %s}".formatted(fields, customFields);
    }

    private String unitFields(Unit unit, Long locationId) {
        return """
                "serialNumber": "NEW-SERIAL", "yearOfProduction": 2020, "model": {"id": %d},
                "equipmentType": {"id": %d}, "location": {"id": %d}"""
                .formatted(unit.getModel().getId(), unit.getEquipmentType().getId(), locationId);
    }

    private String userFields(String emailName, User user, EntityEndpoint endpoint) {
        return """
                "firstName": "New", "lastName": "%s", "sex": "%s", "email": "%s@example.test",
                "phone": "+380000000000\""""
                .formatted(endpoint.name(), user.getSex(), emailName);
    }

    private long findCustomFieldsHistoryCount() {
        return historyRepository.findAll().stream()
                .filter(history -> HistoryAction.UPDATE_CUSTOM_FIELDS.equals(history.getAction()))
                .count();
    }

    private MockHttpServletRequestBuilder postBody(String url, String body) {
        return post(url)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }

    private Worker saveWorker(int index, Role role) {
        var worker = createTestWorker(index, new ArrayList<>());
        worker.setRoles(new HashSet<>(Set.of(role)));
        worker.setCurrentRole(role);
        return workerRepository.save(worker);
    }

    private String url(CustomFieldEntityType entityType) {
        return CONTEXT_PATH + "/custom-fields/" + entityType + "/" + entityIds.get(entityType);
    }

    private String truckUrl() {
        return url(UNIT);
    }

    private MockHttpServletRequestBuilder putBody(String url, String body) {
        return put(url)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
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

    private enum EntityEndpoint {
        COMPANY(CustomFieldEntityType.COMPANY, "/companies"),
        CONTRACT(CustomFieldEntityType.CONTRACT, "/companies/contracts"),
        REGION(CustomFieldEntityType.REGION, "/regions"),
        LOCATION(CustomFieldEntityType.LOCATION, "/regions/locations"),
        TRUCK(CustomFieldEntityType.UNIT, "/trucks"),
        ATTACHMENT(CustomFieldEntityType.UNIT, "/trucks/attachments"),
        WORKER(CustomFieldEntityType.USER, "/workers"),
        CONTACT_PERSON(CustomFieldEntityType.USER, "/contact-people"),
        SERVICE_REQUEST(CustomFieldEntityType.SERVICE_REQUEST, "/service-requests"),
        EMERGENCY_SERVICE_REQUEST(CustomFieldEntityType.SERVICE_REQUEST, "/service-requests/emergencies");

        private final CustomFieldEntityType entityType;
        private final String url;

        EntityEndpoint(CustomFieldEntityType entityType, String url) {
            this.entityType = entityType;
            this.url = CONTEXT_PATH + url;
        }
    }
}
