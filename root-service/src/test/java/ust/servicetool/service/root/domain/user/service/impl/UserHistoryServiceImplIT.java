package ust.servicetool.service.root.domain.user.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryChangeItem;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.HistoryOperationType;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.ContactPersonHistoryDto;
import ust.servicetool.service.root.domain.user.dto.WorkerHistoryDto;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.user.datafactory.ContactPersonTestData.createTestContactPerson;
import static ust.servicetool.service.root.domain.user.datafactory.UserTestData.createTestUser;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class UserHistoryServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private UserHistoryServiceImpl userHistoryService;

    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    private Region firstRegion;
    private Region secondRegion;
    private Company firstCompany;
    private Company secondCompany;
    private Location firstLocation;
    private Location secondLocation;

    private Worker adminWorker;
    private Worker worker;
    private ContactPerson contactPerson;

    @BeforeEach
    void setUp() {
        cleanUp();

        firstRegion = regionRepository.save(createTestRegion(1, false));
        secondRegion = regionRepository.save(createTestRegion(2, false));
        firstCompany = companyRepository.save(createTestCompany(1, false));
        secondCompany = companyRepository.save(createTestCompany(2, false));
        firstLocation = locationRepository.save(createTestLocation(1, false, firstRegion, firstCompany));
        secondLocation = locationRepository.save(createTestLocation(2, false, firstRegion, firstCompany));

        adminWorker = createTestWorker(1, new ArrayList<>());
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        worker = createTestWorker(2, new ArrayList<>(List.of(secondRegion, firstRegion)));
        worker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER, Role.ROLE_SERVICE_COORDINATOR)));
        worker = workerRepository.save(worker);

        contactPerson = contactPersonRepository.save(createTestContactPerson(
                3, firstCompany, new ArrayList<>(List.of(secondLocation, firstLocation))));

        entityManager.flush();
        entityManager.clear();

        reset(authorizedUserService);
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.of(adminWorker));
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    @Test
    void toHistoryDto_shouldReturnWorkerHistoryDtoWithSortedRolesAndRegions_whenUserIsWorker() {
        var result = userHistoryService.toHistoryDto(workerRepository.findById(worker.getId()).orElseThrow());

        assertThat(result).isInstanceOfSatisfying(WorkerHistoryDto.class, workerHistoryDto -> {
            assertThat(workerHistoryDto.getId()).isEqualTo(worker.getId());
            assertThat(workerHistoryDto.getFirstName()).isEqualTo(worker.getFirstName());
            assertThat(workerHistoryDto.getEmail()).isEqualTo(worker.getEmail());
            assertThat(workerHistoryDto.getDeleted()).isFalse();
            assertThat(workerHistoryDto.getRoles())
                    .containsExactly(Role.ROLE_SERVICE_COORDINATOR, Role.ROLE_SERVICE_MANAGER);
            assertThat(workerHistoryDto.getRegions())
                    .extracting(BaseInfoWithDeletedDto::getId)
                    .containsExactly(firstRegion.getId(), secondRegion.getId());
        });
    }

    @Test
    void toHistoryDto_shouldReturnContactPersonHistoryDtoWithSortedLocations_whenUserIsContactPerson() {
        var result = userHistoryService.toHistoryDto(
                contactPersonRepository.findById(contactPerson.getId()).orElseThrow());

        assertThat(result).isInstanceOfSatisfying(ContactPersonHistoryDto.class, contactPersonHistoryDto -> {
            assertThat(contactPersonHistoryDto.getId()).isEqualTo(contactPerson.getId());
            assertThat(contactPersonHistoryDto.getFirstName()).isEqualTo(contactPerson.getFirstName());
            assertThat(contactPersonHistoryDto.getCompany().getId()).isEqualTo(firstCompany.getId());
            assertThat(contactPersonHistoryDto.getCompany().getName()).isEqualTo(firstCompany.getName());
            assertThat(contactPersonHistoryDto.getLocations())
                    .extracting(BaseInfoWithDeletedDto::getId)
                    .containsExactly(firstLocation.getId(), secondLocation.getId());
        });
    }

    @Test
    void toHistoryDto_shouldReturnNull_whenUserIsNeitherWorkerNorContactPerson() {
        var user = userRepository.save(createTestUser(4, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN));

        assertThat(userHistoryService.toHistoryDto(user)).isNull();
    }

    @Test
    void createHistoryForNewUser_shouldSaveCreateWorkerHistory_whenUserIsWorker() {
        userHistoryService.createHistoryForNewUser(workerRepository.findById(worker.getId()).orElseThrow());
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, worker.getId(), HistoryEntityType.WORKER, HistoryOperationType.CREATE,
                            HistoryAction.CREATE_WORKER);
                    assertThat(history.getChanges())
                            .singleElement()
                            .satisfies(changeItem -> {
                                assertThat(changeItem.getNewValue().get("firstName").asText())
                                        .isEqualTo(worker.getFirstName());
                                assertThat(changeItem.getNewValue().get("roles")).hasSize(2);
                                assertThat(changeItem.getNewValue().get("regions")).hasSize(2);
                            });
                });
    }

    @Test
    void createHistoryForNewUser_shouldSaveCreateContactPersonHistory_whenUserIsContactPerson() {
        userHistoryService.createHistoryForNewUser(
                contactPersonRepository.findById(contactPerson.getId()).orElseThrow());
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, contactPerson.getId(), HistoryEntityType.CONTACT_PERSON,
                            HistoryOperationType.CREATE, HistoryAction.CREATE_CONTACT_PERSON);
                    assertThat(history.getChanges())
                            .singleElement()
                            .satisfies(changeItem -> {
                                assertThat(changeItem.getNewValue().get("company").get("id").asLong())
                                        .isEqualTo(firstCompany.getId());
                                assertThat(changeItem.getNewValue().get("locations")).hasSize(2);
                            });
                });
    }

    @Test
    void createHistoryForNewUser_shouldNotSaveHistory_whenUserIsNeitherWorkerNorContactPerson() {
        var user = userRepository.save(createTestUser(4, EnumSet.of(Role.ROLE_ADMIN), Role.ROLE_ADMIN));

        userHistoryService.createHistoryForNewUser(user);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll()).isEmpty();
    }

    @Test
    void createHistoryForUpdatedUser_shouldSaveChangedFields_whenWorkerIsChanged() {
        var workerToUpdate = workerRepository.findById(worker.getId()).orElseThrow();
        var oldWorkerHistoryDto = userHistoryService.toHistoryDto(workerToUpdate);
        workerToUpdate.setFirstName("UpdatedFirstName");
        workerToUpdate.setPhone("999999999");
        workerToUpdate.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        var updatedWorker = workerRepository.save(workerToUpdate);

        userHistoryService.createHistoryForUpdatedUser(oldWorkerHistoryDto, updatedWorker);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, worker.getId(), HistoryEntityType.WORKER, HistoryOperationType.UPDATE,
                            HistoryAction.UPDATE_WORKER);
                    assertThat(history.getChanges())
                            .extracting(HistoryChangeItem::getFieldName)
                            .containsExactlyInAnyOrder("firstName", "phone", "roles");
                    assertThat(history.getChanges())
                            .filteredOn(changeItem -> "firstName".equals(changeItem.getFieldName()))
                            .singleElement()
                            .satisfies(changeItem -> {
                                assertThat(changeItem.getOldValue().asText()).isEqualTo(worker.getFirstName());
                                assertThat(changeItem.getNewValue().asText()).isEqualTo("UpdatedFirstName");
                            });
                });
    }

    @Test
    void createHistoryForUpdatedUser_shouldNotSaveHistory_whenNothingIsChanged() {
        var oldWorkerHistoryDto = userHistoryService.toHistoryDto(
                workerRepository.findById(worker.getId()).orElseThrow());
        entityManager.clear();
        var reloadedWorker = workerRepository.findById(worker.getId()).orElseThrow();

        userHistoryService.createHistoryForUpdatedUser(oldWorkerHistoryDto, reloadedWorker);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll()).isEmpty();
    }

    @Test
    void createHistoryForUpdatedUser_shouldSaveCompanyAndLocationChanges_whenContactPersonIsChanged() {
        var contactPersonToUpdate = contactPersonRepository.findById(contactPerson.getId()).orElseThrow();
        var oldContactPersonHistoryDto = userHistoryService.toHistoryDto(contactPersonToUpdate);
        var thirdLocation = locationRepository.save(createTestLocation(3, false, secondRegion, secondCompany));
        contactPersonToUpdate.setCompany(secondCompany);
        contactPersonToUpdate.getLocations().clear();
        contactPersonToUpdate.getLocations().add(thirdLocation);
        var updatedContactPerson = contactPersonRepository.save(contactPersonToUpdate);

        userHistoryService.createHistoryForUpdatedUser(oldContactPersonHistoryDto, updatedContactPerson);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, contactPerson.getId(), HistoryEntityType.CONTACT_PERSON,
                            HistoryOperationType.UPDATE, HistoryAction.UPDATE_CONTACT_PERSON);
                    assertThat(history.getChanges())
                            .extracting(HistoryChangeItem::getFieldName)
                            .containsExactlyInAnyOrder("company", "locations");
                    assertThat(history.getChanges())
                            .filteredOn(changeItem -> "locations".equals(changeItem.getFieldName()))
                            .singleElement()
                            .satisfies(changeItem -> {
                                assertThat(changeItem.getOldValue()).hasSize(2);
                                assertThat(changeItem.getNewValue()).hasSize(1);
                            });
                });
    }

    @Test
    void createHistoryForUpdatedUserSettings_shouldSaveSettingsAction_whenContactPersonIsChanged() {
        var contactPersonToUpdate = contactPersonRepository.findById(contactPerson.getId()).orElseThrow();
        var oldContactPersonHistoryDto = userHistoryService.toHistoryDto(contactPersonToUpdate);
        contactPersonToUpdate.setEmail("updated.contact@example.com");
        var updatedContactPerson = contactPersonRepository.save(contactPersonToUpdate);

        userHistoryService.createHistoryForUpdatedUserSettings(oldContactPersonHistoryDto, updatedContactPerson);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, contactPerson.getId(), HistoryEntityType.CONTACT_PERSON,
                            HistoryOperationType.UPDATE, HistoryAction.UPDATE_CONTACT_PERSON_SETTINGS);
                    assertThat(history.getChanges())
                            .extracting(HistoryChangeItem::getFieldName)
                            .containsExactly("email");
                });
    }

    @Test
    void createHistoryForDeletedUser_shouldSaveDeleteWorkerHistory_whenWorkerIsDeleted() {
        var workerToDelete = workerRepository.findById(worker.getId()).orElseThrow();
        var oldWorkerHistoryDto = userHistoryService.toHistoryDto(workerToDelete);
        workerToDelete.setDeleted(true);
        workerToDelete.setAuthEnabled(false);
        var deletedWorker = workerRepository.save(workerToDelete);

        userHistoryService.createHistoryForDeletedUser(oldWorkerHistoryDto, deletedWorker);
        entityManager.flush();
        entityManager.clear();

        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertHistory(history, worker.getId(), HistoryEntityType.WORKER, HistoryOperationType.DELETE,
                            HistoryAction.DELETE_WORKER);
                    assertThat(history.getChanges())
                            .extracting(HistoryChangeItem::getFieldName)
                            .containsExactlyInAnyOrder("authEnabled", "deleted");
                });
    }

    private void assertHistory(History history, Long entityId, HistoryEntityType entityType,
                               HistoryOperationType operationType, HistoryAction action) {
        assertThat(history.getEntityId()).isEqualTo(entityId);
        assertThat(history.getEntityType()).isEqualTo(entityType);
        assertThat(history.getLinkedEntityId()).isNull();
        assertThat(history.getOperationType()).isEqualTo(operationType);
        assertThat(history.getAction()).isEqualTo(action);
        assertThat(history.getCreatedByUser().getId()).isEqualTo(adminWorker.getId());
    }

    private void cleanUp() {
        historyRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        regionRepository.deleteAll();
    }
}
