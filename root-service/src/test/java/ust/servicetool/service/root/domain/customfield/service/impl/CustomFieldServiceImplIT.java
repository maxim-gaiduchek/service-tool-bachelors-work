package ust.servicetool.service.root.domain.customfield.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.UpdateCustomFieldsDto;
import ust.servicetool.service.root.domain.customfield.exception.code.CustomFieldExceptionCode;
import ust.servicetool.service.root.domain.customfield.repository.CustomFieldRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.dto.HistorySearchResultDto;
import ust.servicetool.service.root.domain.history.filter.HistoryFilter;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.mapper.ServiceRequestMapper;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.mapper.TruckMapper;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.unit.truck.service.TruckService;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;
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

class CustomFieldServiceImplIT extends AbstractIntegrationTest {

    private static final Set<Role> ALL_ROLES = EnumSet.allOf(Role.class);
    private static final Set<Role> MANAGER_ONLY = Set.of(Role.ROLE_SERVICE_MANAGER);
    private static final Set<Role> ADMIN_ONLY = Set.of(Role.ROLE_ADMIN);
    private static final String CUSTOM_FIELDS_FIELD = "customFields";
    private static final String HIDDEN_VALUE = "HIDDEN VALUE";

    @Autowired
    private CustomFieldServiceImpl customFieldService;

    @Autowired
    private CustomFieldRepository customFieldRepository;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private TruckService truckService;
    @Autowired
    private TruckMapper truckMapper;
    @Autowired
    private ServiceRequestMapper serviceRequestMapper;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private AttachmentRepository attachmentRepository;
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
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Manufacturer manufacturer;
    private EquipmentType equipmentType;
    private Location location;
    private Truck truck;
    private Truck otherTruck;
    private Attachment attachment;
    private ServiceRequest serviceRequest;
    private Worker worker;
    private ContactPerson contactPerson;
    private Map<CustomFieldEntityType, Long> entityIds;

    @BeforeEach
    void setUp() {
        customFieldRepository.deleteAll();
        historyRepository.deleteAll();
        serviceRequestRepository.deleteAll();
        truckRepository.deleteAll();
        attachmentRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();

        var region = regionRepository.save(createTestRegion(1, false));
        var company = companyRepository.save(createTestCompany(1, false));
        location = locationRepository.save(createTestLocation(1, false, region, company));
        manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        var attachmentManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.ATTACHMENT, false));
        var attachmentType = equipmentTypeRepository.save(createTestEquipmentType(2, UnitType.ATTACHMENT, false));

        var model = modelRepository.save(createTestModel(1, manufacturer, false));
        var attachmentModel = modelRepository.save(createTestModel(2, attachmentManufacturer, false));
        truck = truckRepository.save(createTestTruck(1, model, equipmentType, location, false));
        otherTruck = truckRepository.save(createTestTruck(2, model, equipmentType, location, false));
        attachment = attachmentRepository.save(
                createTestAttachment(1, attachmentModel, attachmentType, location, false));

        contactPerson = contactPersonRepository.save(
                createTestContactPerson(1, company, new ArrayList<>(List.of(location))));
        var newWorker = createTestWorker(1, new ArrayList<>(List.of(region)));
        newWorker.setRoles(new HashSet<>(Role.WORKER_ROLES));
        worker = workerRepository.save(newWorker);

        var requestType = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, false));
        var requestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        serviceRequest = serviceRequestRepository.save(createTestServiceRequest(1, "Issue", LocalDate.now(),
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

        flushAndClear();
        authorize(worker, Role.ROLE_SERVICE_COORDINATOR);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void findAll_shouldReturnOnlyCustomFieldsVisibleToCurrentRole(Role role) {
        var visibleToAll = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var visibleToRole = save(createTestCustomField(1, UNIT, truck.getId(), Set.of(role)));
        save(createTestCustomField(2, UNIT, truck.getId(), EnumSet.complementOf(EnumSet.of(role))));
        authorize(Role.ROLE_COMPANY_CONTACT_PERSON == role ? contactPerson : worker, role);

        var result = customFieldService.findAll(UNIT, truck.getId());

        assertThat(result)
                .extracting(CustomFieldDto::getId)
                .containsExactly(visibleToAll.getId(), visibleToRole.getId());
    }

    @Test
    void findAll_shouldFollowCurrentRole_whenUserSwitchesIt() {
        var managerCustomField = save(createTestCustomField(0, UNIT, truck.getId(), MANAGER_ONLY));
        var adminCustomField = save(createTestCustomField(1, UNIT, truck.getId(), ADMIN_ONLY));

        authorize(worker, Role.ROLE_SERVICE_MANAGER);
        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .extracting(CustomFieldDto::getId)
                .containsExactly(managerCustomField.getId());

        authorize(worker, Role.ROLE_ADMIN);
        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .extracting(CustomFieldDto::getId)
                .containsExactly(adminCustomField.getId());
    }

    @Test
    void findAll_shouldReturnNothing_whenCurrentRoleIsNull() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        authorize(worker, null);

        assertThat(customFieldService.findAll(UNIT, truck.getId())).isEmpty();
    }

    @Test
    void findAll_shouldReturnNothing_whenCurrentRoleIsNotGranted() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        authorize(contactPerson, Role.ROLE_ADMIN);

        assertThat(customFieldService.findAll(UNIT, truck.getId())).isEmpty();
    }

    @Test
    void findAll_shouldReturnNothing_whenUserIsDeleted() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        worker.setDeleted(true);

        assertThat(customFieldService.findAll(UNIT, truck.getId())).isEmpty();
    }

    @Test
    void findAll_shouldReturnVisibleRolesOnlyToWorkers() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));

        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .singleElement()
                .satisfies(dto -> assertThat(dto.getVisibleRoles()).isEqualTo(ALL_ROLES));

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .singleElement()
                .satisfies(dto -> assertThat(dto.getVisibleRoles()).isNull());
    }

    @Test
    void findAll_shouldNotExecuteMoreQueries_whenThereAreMoreCustomFields() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        for (int i = 0; i < 5; i++) {
            save(createTestCustomField(i, UNIT, otherTruck.getId(), ALL_ROLES));
        }

        var oneCustomFieldQueries = countQueries(() -> customFieldService.findAll(UNIT, truck.getId()));
        var manyCustomFieldsQueries = countQueries(() -> customFieldService.findAll(UNIT, otherTruck.getId()));

        assertThat(manyCustomFieldsQueries).isEqualTo(oneCustomFieldQueries);
    }

    @Test
    void update_shouldCreateTrimmedCustomFieldsInGivenOrder() {
        var result = customFieldService.update(UNIT, truck.getId(), update(List.of(
                newDto(" First ", " 1 "),
                newDto("Second", "2"),
                newDto("First", "3"))));
        flushAndClear();

        assertThat(result)
                .extracting(CustomFieldDto::getKey, CustomFieldDto::getValue)
                .containsExactly(
                        tuple("First", "1"),
                        tuple("Second", "2"),
                        tuple("First", "3"));
        assertThat(findAllOfTruck())
                .extracting(CustomField::getValue)
                .containsExactly("1", "2", "3");
        assertThat(findAllOfTruck())
                .allSatisfy(customField -> assertThat(customField.getVisibleRoles()).isEqualTo(ALL_ROLES));
    }

    @Test
    void update_shouldNotTouchHiddenCustomFields_whenAllVisibleAreDeleted() {
        save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var hidden = save(createTestCustomField(1, UNIT, truck.getId(), MANAGER_ONLY));
        flushAndClear();
        var hiddenBefore = customFieldRepository.findById(hidden.getId()).orElseThrow().getUpdatedAt();
        flushAndClear();

        var result = customFieldService.update(UNIT, truck.getId(), update(List.of()));
        flushAndClear();

        assertThat(result).isEmpty();
        assertThat(findAllOfTruck())
                .singleElement()
                .satisfies(customField -> {
                    assertThat(customField.getId()).isEqualTo(hidden.getId());
                    assertThat(customField.getKey()).isEqualTo(hidden.getKey());
                    assertThat(customField.getValue()).isEqualTo(hidden.getValue());
                    assertThat(customField.getSortOrder()).isEqualTo(1);
                    assertThat(customField.getVisibleRoles()).isEqualTo(MANAGER_ONLY);
                    assertThat(customField.getUpdatedAt()).isEqualTo(hiddenBefore);
                });
    }

    @Test
    void update_shouldKeepPositionsOfHiddenCustomFields_whenVisibleAreReordered() {
        var first = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var firstHidden = save(createTestCustomField(1, UNIT, truck.getId(), MANAGER_ONLY));
        var second = save(createTestCustomField(2, UNIT, truck.getId(), ALL_ROLES));
        var secondHidden = save(createTestCustomField(3, UNIT, truck.getId(), MANAGER_ONLY));
        var third = save(createTestCustomField(4, UNIT, truck.getId(), ALL_ROLES));

        customFieldService.update(UNIT, truck.getId(), update(List.of(
                dto(third), dto(first), newDto("New", "new"), dto(second))));
        flushAndClear();

        assertThat(findAllOfTruck())
                .extracting(CustomField::getValue)
                .containsExactly(third.getValue(), firstHidden.getValue(), first.getValue(),
                        secondHidden.getValue(), "new", second.getValue());
    }

    @Test
    void update_shouldDeleteVisibleCustomFields_whenTheyAreMissingInList() {
        var mentioned = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var missing = save(createTestCustomField(1, UNIT, truck.getId(), ALL_ROLES));
        var ofOtherTruck = save(createTestCustomField(1, UNIT, otherTruck.getId(), ALL_ROLES));
        var dto = dto(mentioned);
        dto.setValue("Changed");

        var result = customFieldService.update(UNIT, truck.getId(), update(List.of(dto)));
        flushAndClear();

        assertThat(result)
                .extracting(CustomFieldDto::getValue)
                .containsExactly("Changed");
        assertThat(findAllOfTruck())
                .extracting(CustomField::getId, CustomField::getValue)
                .containsExactly(tuple(mentioned.getId(), "Changed"));
        assertThat(customFieldRepository.existsById(missing.getId())).isFalse();
        assertThat(customFieldRepository.existsById(ofOtherTruck.getId())).isTrue();
    }

    @Test
    void update_shouldCreateUpdateAndDeleteCustomFieldsTogether() {
        var updated = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var deleted = save(createTestCustomField(1, UNIT, truck.getId(), ALL_ROLES));
        var hidden = save(createTestCustomField(2, UNIT, truck.getId(), MANAGER_ONLY));
        var dto = dto(updated);
        dto.setKey("Changed");

        customFieldService.update(UNIT, truck.getId(), update(List.of(dto, newDto("New", "new"))));
        flushAndClear();

        assertThat(findAllOfTruck())
                .extracting(CustomField::getKey)
                .containsExactly("Changed", hidden.getKey(), "New");
        assertThat(customFieldRepository.existsById(deleted.getId())).isFalse();
    }

    @Test
    void update_shouldUpdateVisibleRoles() {
        var customField = save(createTestCustomField(0, UNIT, truck.getId(), Role.WORKER_ROLES));
        var dto = dto(customField);
        dto.setVisibleRoles(ALL_ROLES);

        customFieldService.update(UNIT, truck.getId(), update(List.of(dto)));
        flushAndClear();

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .extracting(CustomFieldDto::getId)
                .containsExactly(customField.getId());
    }

    @Test
    void update_shouldThrowSameException_whenIdIsHiddenForeignOrUnknown() {
        var hidden = save(createTestCustomField(0, UNIT, truck.getId(), MANAGER_ONLY));
        var ofOtherTruck = save(createTestCustomField(0, UNIT, otherTruck.getId(), ALL_ROLES));
        var ofAttachment = save(createTestCustomField(0, UNIT, attachment.getId(), ALL_ROLES));
        var ofServiceRequest = save(createTestCustomField(0, SERVICE_REQUEST, serviceRequest.getId(), ALL_ROLES));
        var unknownId = GenerationUtils.generateRandomPositiveLongNotIn(hidden.getId(), ofOtherTruck.getId(),
                ofAttachment.getId(), ofServiceRequest.getId());
        var truckId = truck.getId();

        for (var id : List.of(hidden.getId(), ofOtherTruck.getId(), ofAttachment.getId(),
                ofServiceRequest.getId(), unknownId)) {
            var dto = newDto("Key", "Value");
            dto.setId(id);
            var updateDto = update(List.of(dto));

            assertThatThrownBy(() -> customFieldService.update(UNIT, truckId, updateDto))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasFieldOrPropertyWithValue("exceptionCode", CustomFieldExceptionCode.CUSTOM_FIELD_DOES_NOT_EXIST);
        }
        flushAndClear();

        assertThat(customFieldRepository.findAll()).hasSize(4);
    }

    @Test
    void update_shouldThrowException_whenIdIsSpecifiedMoreThanOnce() {
        var customField = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var truckId = truck.getId();
        var updateDto = update(List.of(dto(customField), dto(customField)));

        assertThatThrownBy(() -> customFieldService.update(UNIT, truckId, updateDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CustomFieldExceptionCode.CUSTOM_FIELD_IS_SPECIFIED_MORE_THAN_ONCE);
    }

    @Test
    void update_shouldThrowException_whenCustomFieldIsNotVisibleToCurrentRole() {
        var dto = newDto("Key", "Value");
        dto.setVisibleRoles(MANAGER_ONLY);
        var updateDto = update(List.of(dto));
        var truckId = truck.getId();

        assertThatThrownBy(() -> customFieldService.update(UNIT, truckId, updateDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CustomFieldExceptionCode.CUSTOM_FIELD_MUST_BE_VISIBLE_TO_CURRENT_ROLE);
    }

    @Test
    void update_shouldThrowException_whenThereIsNoCurrentRole() {
        authorize(worker, null);
        var updateDto = update(List.of());
        var truckId = truck.getId();
        var serviceRequestId = serviceRequest.getId();

        assertThatThrownBy(() -> customFieldService.update(UNIT, truckId, updateDto))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        CustomFieldExceptionCode.CUSTOM_FIELDS_CANNOT_BE_CHANGED_WITHOUT_CURRENT_ROLE);
        assertThatThrownBy(() -> customFieldService.update(SERVICE_REQUEST, serviceRequestId, updateDto))
                .isInstanceOf(AccessException.class);
    }

    @Test
    void update_shouldNotCreateHistory_whenNothingChanges() {
        var customField = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));

        customFieldService.update(UNIT, truck.getId(), update(List.of(dto(customField))));
        flushAndClear();

        assertThat(historyRepository.findAll()).isEmpty();
    }

    @Test
    void findAllHistory_shouldShowCustomFieldsOnlyToTheirRoles() {
        var hiddenDto = newDto("Hidden", HIDDEN_VALUE);
        hiddenDto.setVisibleRoles(Role.WORKER_ROLES);
        customFieldService.update(UNIT, truck.getId(), update(List.of(newDto("Open", "open"), hiddenDto)));
        flushAndClear();

        assertThat(findNewCustomFields(findTruckHistory())).hasSize(2);

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        var newCustomFields = findNewCustomFields(findTruckHistory());
        assertThat(newCustomFields)
                .singleElement()
                .satisfies(customField -> {
                    assertThat(customField.get("value").asText()).isEqualTo("open");
                    assertThat(customField.has("visibleRoles")).isFalse();
                });
        assertThat(toJson(historyRepository.findAll().getFirst().getChanges())).contains(HIDDEN_VALUE);
    }

    @Test
    void findAllHistory_shouldCountAndPageOnlyVisibleRows() {
        for (int i = 0; i < 3; i++) {
            var hiddenDto = newDto("Hidden " + i, HIDDEN_VALUE);
            hiddenDto.setVisibleRoles(Role.WORKER_ROLES);
            addToTruck(hiddenDto);
            addToTruck(newDto("Open " + i, "open"));
        }
        flushAndClear();

        assertThat(findTruckHistory().getTotalMatches()).isEqualTo(6L);

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        var firstPage = findHistory(truck.getId(), HistoryEntityType.TRUCK, 1, 2);
        var secondPage = findHistory(truck.getId(), HistoryEntityType.TRUCK, 2, 2);
        assertThat(firstPage.getTotalMatches()).isEqualTo(3L);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getHistories()).hasSize(2);
        assertThat(secondPage.getHistories()).hasSize(1);
        assertThat(toJson(firstPage) + toJson(secondPage)).doesNotContain(HIDDEN_VALUE, "Hidden");
        assertThat(firstPage.getHistories())
                .allSatisfy(history -> assertThat(history.getChanges()).isNotEmpty());

        authorize(worker, null);
        assertThat(findTruckHistory().getTotalMatches()).isZero();
    }

    @Test
    void findAllHistory_shouldUseRolesOfThatTime_whenVisibilityChanges() {
        var dto = newDto("Key", HIDDEN_VALUE);
        dto.setVisibleRoles(Role.WORKER_ROLES);
        customFieldService.update(UNIT, truck.getId(), update(List.of(dto)));
        flushAndClear();
        var opened = dto(findAllOfTruck().getFirst());
        opened.setValue("open");
        opened.setVisibleRoles(ALL_ROLES);
        customFieldService.update(UNIT, truck.getId(), update(List.of(opened)));
        flushAndClear();

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        var historyAfterOpening = findTruckHistory();
        assertThat(historyAfterOpening.getTotalMatches()).isEqualTo(1L);
        assertThat(toJson(historyAfterOpening)).doesNotContain(HIDDEN_VALUE);
        assertThat(historyAfterOpening.getHistories().getFirst().getChanges().getFirst().getOldValue()).isEmpty();

        authorize(worker, Role.ROLE_SERVICE_COORDINATOR);
        opened.setValue(HIDDEN_VALUE);
        opened.setVisibleRoles(Role.WORKER_ROLES);
        customFieldService.update(UNIT, truck.getId(), update(List.of(opened)));
        flushAndClear();

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        var historyAfterHiding = findTruckHistory();
        assertThat(historyAfterHiding.getTotalMatches()).isEqualTo(2L);
        assertThat(toJson(historyAfterHiding)).doesNotContain(HIDDEN_VALUE);
    }

    @Test
    void findAllHistory_shouldHideChangeOfVisibleRolesFromClients() {
        var customField = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        var dto = dto(customField);
        dto.setVisibleRoles(EnumSet.of(Role.ROLE_SERVICE_COORDINATOR, Role.ROLE_COMPANY_CONTACT_PERSON));
        customFieldService.update(UNIT, truck.getId(), update(List.of(dto)));
        flushAndClear();

        assertThat(findTruckHistory().getTotalMatches()).isEqualTo(1L);

        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(findTruckHistory().getTotalMatches()).isZero();
    }

    @Test
    void entitySnapshotsAndDtos_shouldNotContainCustomFields() {
        var truckCustomField = createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES);
        truckCustomField.setValue(HIDDEN_VALUE);
        save(truckCustomField);
        var requestCustomField = createTestCustomField(0, SERVICE_REQUEST, serviceRequest.getId(), ALL_ROLES);
        requestCustomField.setValue(HIDDEN_VALUE);
        save(requestCustomField);
        flushAndClear();
        var savedTruck = truckRepository.findById(truck.getId()).orElseThrow();
        var savedRequest = serviceRequestRepository.findById(serviceRequest.getId()).orElseThrow();

        assertThat(toJson(truckMapper.toFullInfoDto(savedTruck))).doesNotContain(HIDDEN_VALUE, CUSTOM_FIELDS_FIELD);
        assertThat(toJson(truckMapper.toHistoryDto(savedTruck))).doesNotContain(HIDDEN_VALUE, CUSTOM_FIELDS_FIELD);
        assertThat(toJson(serviceRequestMapper.toDto(savedRequest))).doesNotContain(HIDDEN_VALUE, CUSTOM_FIELDS_FIELD);
        assertThat(toJson(serviceRequestMapper.toHistoryDto(savedRequest)))
                .doesNotContain(HIDDEN_VALUE, CUSTOM_FIELDS_FIELD);

        truckService.update(truck.getId(), buildTruckUpdateDto(savedTruck));
        flushAndClear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> assertThat(toJson(history.getChanges()))
                        .doesNotContain(HIDDEN_VALUE, CUSTOM_FIELDS_FIELD));
        assertThat(findAllOfTruck()).hasSize(1);
    }

    @Test
    void unitTable_shouldNotHaveTechnicalDescriptionColumn() {
        var columns = entityManager.createNativeQuery("""
                        select count(*)
                        from information_schema.columns
                        where table_schema = 'public'
                          and table_name = 'unit'
                          and column_name = 'technical_description'
                        """)
                .getSingleResult();

        assertThat(((Number) columns).longValue()).isZero();
    }

    @ParameterizedTest
    @EnumSource(CustomFieldEntityType.class)
    void update_shouldCreateCustomFieldsAndHistoryOfEveryEntityType(CustomFieldEntityType entityType) {
        var entityId = entityIds.get(entityType);
        var historyEntityType = switch (entityType) {
            case COMPANY -> HistoryEntityType.COMPANY;
            case CONTRACT -> HistoryEntityType.CONTRACT;
            case REGION -> HistoryEntityType.REGION;
            case LOCATION -> HistoryEntityType.LOCATION;
            case USER -> HistoryEntityType.CONTACT_PERSON;
            case UNIT -> HistoryEntityType.TRUCK;
            case SERVICE_REQUEST -> HistoryEntityType.SERVICE_REQUEST;
        };

        customFieldService.update(entityType, entityId, update(List.of(newDto("Key", "Value"))));
        flushAndClear();

        assertThat(customFieldService.findAll(entityType, entityId))
                .extracting(CustomFieldDto::getValue)
                .containsExactly("Value");
        assertThat(customFieldRepository.findAll())
                .singleElement()
                .satisfies(customField -> {
                    assertThat(customField.getEntityType()).isEqualTo(entityType);
                    assertThat(customField.getEntityId()).isEqualTo(entityId);
                });
        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertThat(history.getEntityId()).isEqualTo(entityId);
                    assertThat(history.getEntityType()).isEqualTo(historyEntityType);
                    assertThat(history.getAction()).isEqualTo(HistoryAction.UPDATE_CUSTOM_FIELDS);
                    assertThat(history.isRestricted()).isTrue();
                    assertThat(history.getVisibleRoles()).isEqualTo(ALL_ROLES);
                });
    }

    @Test
    void update_shouldWriteHistoryOfAttachmentAndWorker() {
        customFieldService.update(UNIT, attachment.getId(), update(List.of(newDto("Key", "Value"))));
        customFieldService.update(CustomFieldEntityType.USER, worker.getId(), update(List.of(newDto("Key", "Value"))));
        flushAndClear();

        assertThat(historyRepository.findAll())
                .extracting(History::getEntityId, History::getEntityType)
                .containsExactlyInAnyOrder(
                        tuple(attachment.getId(), HistoryEntityType.ATTACHMENT),
                        tuple(worker.getId(), HistoryEntityType.WORKER));
    }

    @Test
    void findAllHistory_shouldHideRecordFromAdmin_whenItsRolesLackAdmin() {
        authorize(worker, Role.ROLE_SERVICE_MANAGER);
        var managerDto = newDto("Manager", HIDDEN_VALUE);
        managerDto.setVisibleRoles(MANAGER_ONLY);
        customFieldService.update(UNIT, truck.getId(), update(List.of(managerDto)));
        flushAndClear();

        assertThat(findTruckHistory().getTotalMatches()).isEqualTo(1L);
        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> assertThat(history.getVisibleRoles()).isEqualTo(MANAGER_ONLY));

        authorize(worker, Role.ROLE_ADMIN);
        assertThat(findTruckHistory().getTotalMatches()).isZero();
    }

    @Test
    void findAllHistory_shouldNotShowReorderOfHiddenCustomFieldsToClients() {
        var first = save(createTestCustomField(0, UNIT, truck.getId(), Role.WORKER_ROLES));
        var second = save(createTestCustomField(1, UNIT, truck.getId(), Role.WORKER_ROLES));
        var open = save(createTestCustomField(2, UNIT, truck.getId(), ALL_ROLES));
        flushAndClear();

        customFieldService.update(UNIT, truck.getId(), update(List.of(dto(second), dto(first), dto(open))));
        flushAndClear();

        assertThat(findTruckHistory().getTotalMatches()).isEqualTo(1L);
        authorize(contactPerson, Role.ROLE_COMPANY_CONTACT_PERSON);
        assertThat(findTruckHistory().getTotalMatches()).isZero();
    }

    @ParameterizedTest
    @EnumSource(CustomFieldEntityType.class)
    void findAllAndUpdate_shouldThrowException_whenEntityDoesNotExist(CustomFieldEntityType entityType) {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                entityIds.values().toArray(Long[]::new));
        var updateDto = update(List.of(newDto("Key", "Value")));

        assertThatThrownBy(() -> customFieldService.findAll(entityType, nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> customFieldService.update(entityType, nonExistingId, updateDto))
                .isInstanceOf(EntityNotFoundException.class);
        assertThat(customFieldRepository.findAll()).isEmpty();
    }

    @Test
    void findAll_shouldNotMixEntityTypes_whenEntityIdsAreEqual() {
        var ofUnit = save(createTestCustomField(0, UNIT, truck.getId(), ALL_ROLES));
        Arrays.stream(CustomFieldEntityType.values())
                .filter(entityType -> entityType != UNIT)
                .forEach(entityType -> save(createTestCustomField(1, entityType, truck.getId(), ALL_ROLES)));

        assertThat(customFieldService.findAll(UNIT, truck.getId()))
                .extracting(CustomFieldDto::getId)
                .containsExactly(ofUnit.getId());
    }

    @ParameterizedTest
    @EnumSource(value = CustomFieldEntityType.class, names = {"COMPANY", "REGION", "LOCATION", "USER", "UNIT"})
    void update_shouldUpdateCustomFields_whenEntityIsDeleted(CustomFieldEntityType entityType) {
        var entityId = entityIds.get(entityType);
        companyRepository.findById(entityIds.get(CustomFieldEntityType.COMPANY)).orElseThrow().setDeleted(true);
        regionRepository.findById(entityIds.get(CustomFieldEntityType.REGION)).orElseThrow().setDeleted(true);
        locationRepository.findById(location.getId()).orElseThrow().setDeleted(true);
        contactPersonRepository.findById(contactPerson.getId()).orElseThrow().setDeleted(true);
        truckRepository.findById(truck.getId()).orElseThrow().setDeleted(true);
        flushAndClear();

        customFieldService.update(entityType, entityId, update(List.of(newDto("Key", "Value"))));
        flushAndClear();

        assertThat(customFieldService.findAll(entityType, entityId))
                .extracting(CustomFieldDto::getValue)
                .containsExactly("Value");
    }

    private TruckDto buildTruckUpdateDto(Truck truckToUpdate) {
        var truckDto = truckMapper.toDto(truckToUpdate);
        truckDto.setDescription("Changed description");
        return truckDto;
    }

    private CustomField save(CustomField customField) {
        return customFieldRepository.saveAndFlush(customField);
    }

    private List<CustomField> findAllOfTruck() {
        return customFieldRepository.findAllByEntityTypeAndEntityIdOrderBySortOrderAscIdAsc(
                UNIT, truck.getId());
    }

    private CustomFieldDto newDto(String key, String value) {
        return CustomFieldDto.builder()
                .key(key)
                .value(value)
                .visibleRoles(ALL_ROLES)
                .build();
    }

    private CustomFieldDto dto(CustomField customField) {
        return CustomFieldDto.builder()
                .id(customField.getId())
                .key(customField.getKey())
                .value(customField.getValue())
                .visibleRoles(new HashSet<>(customField.getVisibleRoles()))
                .build();
    }

    private void addToTruck(CustomFieldDto customFieldDto) {
        var customFieldDtos = new ArrayList<>(customFieldService.findAll(UNIT, truck.getId()));
        customFieldDtos.add(customFieldDto);
        customFieldService.update(UNIT, truck.getId(), update(customFieldDtos));
    }

    private UpdateCustomFieldsDto update(List<CustomFieldDto> customFields) {
        return UpdateCustomFieldsDto.builder()
                .customFields(customFields)
                .build();
    }

    private HistorySearchResultDto findTruckHistory() {
        return findHistory(truck.getId(), HistoryEntityType.TRUCK);
    }

    private HistorySearchResultDto findHistory(Long entityId, HistoryEntityType entityType) {
        return findHistory(entityId, entityType, 1, 20);
    }

    private HistorySearchResultDto findHistory(Long entityId, HistoryEntityType entityType, int page, int pageSize) {
        return historyService.findAll(HistoryFilter.builder()
                .entityIds(List.of(entityId))
                .entityTypes(List.of(entityType))
                .page(page)
                .pageSize(pageSize)
                .build());
    }

    private List<JsonNode> findNewCustomFields(HistorySearchResultDto historySearchResultDto) {
        var customFields = new ArrayList<JsonNode>();
        historySearchResultDto.getHistories().getFirst().getChanges().getFirst().getNewValue()
                .forEach(customFields::add);
        return customFields;
    }

    private String toJson(Object object) {
        return objectMapper.valueToTree(object).toString();
    }

    private long countQueries(Runnable action) {
        flushAndClear();
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        action.run();
        return statistics.getPrepareStatementCount();
    }

    private void authorize(User user, Role currentRole) {
        user.setCurrentRole(currentRole);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(user);
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.of(user));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
