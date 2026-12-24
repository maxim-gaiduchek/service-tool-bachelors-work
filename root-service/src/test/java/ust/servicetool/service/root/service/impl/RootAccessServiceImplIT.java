package ust.servicetool.service.root.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.Contract;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.request.ServiceRequest;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class RootAccessServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private RootAccessServiceImpl accessService;

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private ServiceRequestTypeRepository serviceRequestTypeRepository;

    @Autowired
    private ServiceRequestStatusRepository serviceRequestStatusRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private ContactPersonRepository contactPersonRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private TruckRepository truckRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;

    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private SecurityProvider securityProvider;

    private Location secondLocation;
    private Company firstCompany;
    private Company secondCompany;
    private Truck firstTruck;
    private Truck secondTruck;
    private Contract firstContract;
    private Contract secondContract;
    private ServiceRequest firstServiceRequest;
    private ServiceRequest secondServiceRequest;
    private ContactPerson contactPerson;
    private Worker coordinator;
    private Worker manager;
    private Worker coordinatorWithoutRegions;

    @BeforeEach
    void setUp() {
        serviceRequestRepository.deleteAll();
        contractRepository.deleteAll();
        serviceRequestTypeRepository.deleteAll();
        serviceRequestStatusRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        truckRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();

        var firstRegion = regionRepository.save(createTestRegion(1, false));
        var secondRegion = regionRepository.save(createTestRegion(2, false));
        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));
        var firstLocation = locationRepository.save(createTestLocation(1, false, firstRegion, firstCompany));
        secondLocation = locationRepository.save(createTestLocation(2, false, secondRegion, secondCompany));

        var manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        var equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        var model = modelRepository.save(createTestModel(1, manufacturer, false));
        firstTruck = truckRepository.save(createTestTruck(1, model, equipmentType, firstLocation, false));
        secondTruck = truckRepository.save(createTestTruck(2, model, equipmentType, secondLocation, false));

        contactPerson = contactPersonRepository.save(
                createTestContactPerson(1, firstCompany, new ArrayList<>(List.of(firstLocation))));
        coordinator = workerRepository.save(createTestWorker(1, new ArrayList<>(List.of(firstRegion))));
        coordinatorWithoutRegions = workerRepository.save(createTestWorker(2, new ArrayList<>()));
        var managerWorker = createTestWorker(3, new ArrayList<>());
        managerWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)));
        managerWorker.setCurrentRole(Role.ROLE_SERVICE_MANAGER);
        manager = workerRepository.save(managerWorker);

        firstContract = contractRepository.save(
                createTestContract(1, UnitOwnershipType.SALE, LocalDate.now().minusDays(10), null, firstCompany));
        secondContract = contractRepository.save(
                createTestContract(2, UnitOwnershipType.RENTAL, LocalDate.now().minusDays(10), null, secondCompany));

        var requestType = serviceRequestTypeRepository.save(createTestServiceRequestType(1, false, false));
        var requestStatus = serviceRequestStatusRepository.save(
                createTestServiceRequestStatus(1, ServiceRequestStatusGroup.PENDING, false, true, false));
        firstServiceRequest = serviceRequestRepository.save(createTestServiceRequest(1, "First issue",
                LocalDate.now(), LocalTime.NOON, null, requestType, requestStatus,
                List.of(firstTruck), contactPerson));
        secondServiceRequest = serviceRequestRepository.save(createTestServiceRequest(2, "Second issue",
                LocalDate.now(), LocalTime.NOON, null, requestType, requestStatus,
                List.of(secondTruck), contactPerson));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void hasAccessToCompany_shouldAllowCoordinator_whenCompanyHasLocationInOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToCompany(firstCompany.getId())).isTrue();
    }

    @Test
    void hasAccessToCompany_shouldDenyCoordinator_whenCompanyHasNoLocationInOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToCompany(secondCompany.getId())).isFalse();
    }

    @Test
    void hasAccessToCompany_shouldAllowManager_whenCompanyIsOutsideOwnRegions() {
        authorize(manager.getId(), Role.ROLE_SERVICE_MANAGER);

        assertThat(accessService.hasAccessToCompany(secondCompany.getId())).isTrue();
    }

    @Test
    void hasAccessToCompany_shouldAllowContactPerson_onlyForOwnCompany() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToCompany(firstCompany.getId())).isTrue();
        assertThat(accessService.hasAccessToCompany(secondCompany.getId())).isFalse();
    }

    @Test
    void hasAccessToUnits_shouldAllowContactPerson_whenAllUnitsAreInOwnLocations() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToUnits(List.of(firstTruck.getId()))).isTrue();
    }

    @Test
    void hasAccessToUnits_shouldDenyContactPerson_whenAnyUnitIsInForeignLocation() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToUnits(List.of(firstTruck.getId(), secondTruck.getId()))).isFalse();
    }

    @Test
    void hasAccessToUnits_shouldThrowEntityNotFoundException_whenUnitDoesNotExist() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);
        var missingUnitId = GenerationUtils.generateRandomPositiveLongNotIn(firstTruck.getId(), secondTruck.getId());

        assertThatThrownBy(() -> accessService.hasAccessToUnits(List.of(missingUnitId)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void hasAccessToUnit_shouldAllowServiceManager_whenUnitIsOutsideOwnRegions() {
        authorize(manager.getId(), Role.ROLE_SERVICE_MANAGER);

        assertThat(accessService.hasAccessToUnit(secondTruck.getId())).isTrue();
        assertThat(accessService.hasAccessToLocation(secondLocation.getId())).isTrue();
        assertThat(accessService.hasAccessToRegion(secondLocation.getRegion().getId())).isTrue();
    }

    @Test
    void hasAccessToUnit_shouldDenyCoordinator_whenUnitIsOutsideOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToUnit(secondTruck.getId())).isFalse();
    }

    @Test
    void hasAccessToContract_shouldAllowCoordinator_whenCompanyHasLocationInOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToContract(firstContract.getId())).isTrue();
    }

    @Test
    void hasAccessToContract_shouldDenyCoordinator_whenCompanyHasNoLocationInOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToContract(secondContract.getId())).isFalse();
    }

    @Test
    void hasAccessToContract_shouldDenyCoordinator_whenCoordinatorHasNoRegions() {
        authorize(coordinatorWithoutRegions.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToContract(firstContract.getId())).isFalse();
    }

    @Test
    void hasAccessToContract_shouldAllowContactPerson_whenContractBelongsToOwnCompany() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToContract(firstContract.getId())).isTrue();
    }

    @Test
    void hasAccessToContract_shouldDenyContactPerson_whenContractBelongsToForeignCompany() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToContract(secondContract.getId())).isFalse();
    }

    @Test
    void hasAccessToContract_shouldAllowServiceManager_whenContractBelongsToAnyCompany() {
        authorize(manager.getId(), Role.ROLE_SERVICE_MANAGER);

        assertThat(accessService.hasAccessToContract(secondContract.getId())).isTrue();
    }

    @Test
    void hasAccessToServiceRequest_shouldAllowCoordinator_whenUnitIsInOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToServiceRequest(firstServiceRequest.getId())).isTrue();
    }

    @Test
    void hasAccessToServiceRequest_shouldDenyCoordinator_whenUnitIsOutsideOwnRegions() {
        authorize(coordinator.getId(), Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.hasAccessToServiceRequest(secondServiceRequest.getId())).isFalse();
    }

    @Test
    void hasAccessToServiceRequest_shouldAllowContactPerson_whenUnitIsInOwnLocation() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToServiceRequest(firstServiceRequest.getId())).isTrue();
    }

    @Test
    void hasAccessToServiceRequest_shouldDenyContactPerson_whenUnitIsInForeignLocation() {
        authorize(contactPerson.getId(), Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToServiceRequest(secondServiceRequest.getId())).isFalse();
    }

    @Test
    void hasAccessToServiceRequestForUser_shouldAllowCoordinator_whenUnitIsInOwnRegions() {
        assertThat(accessService.hasAccessToServiceRequest(firstServiceRequest.getId(), coordinator.getId(),
                Set.of(Role.ROLE_SERVICE_COORDINATOR))).isTrue();
        verifyNoInteractions(securityProvider);
    }

    @Test
    void hasAccessToServiceRequestForUser_shouldDenyCoordinator_whenUnitIsOutsideOwnRegions() {
        assertThat(accessService.hasAccessToServiceRequest(secondServiceRequest.getId(), coordinator.getId(),
                Set.of(Role.ROLE_SERVICE_COORDINATOR))).isFalse();
    }

    @Test
    void hasAccessToServiceRequestForUser_shouldAllowManager_whenUnitIsOutsideOwnRegions() {
        assertThat(accessService.hasAccessToServiceRequest(secondServiceRequest.getId(),
                coordinatorWithoutRegions.getId(), Set.of(Role.ROLE_SERVICE_MANAGER))).isTrue();
    }

    @Test
    void hasAccessToServiceRequest_shouldAllowAdmin_whenUnitIsOutsideOwnRegions() {
        authorize(coordinatorWithoutRegions.getId(), Role.ROLE_ADMIN);

        assertThat(accessService.hasAccessToServiceRequest(secondServiceRequest.getId())).isTrue();
    }

    private void authorize(Long userId, Role role) {
        var authentication = JwtAuthentication.builder()
                .userId(userId)
                .roles(Set.of(role))
                .authenticated(true)
                .build();
        when(securityProvider.fetchUserAuth()).thenReturn(authentication);
        when(securityProvider.fetchUserId()).thenReturn(userId);
    }
}
