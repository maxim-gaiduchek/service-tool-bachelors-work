package ust.servicetool.service.root.domain.history.service.impl;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.history.History;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.exception.HistoryException;
import ust.servicetool.service.root.domain.history.exception.code.HistoryExceptionCode;
import ust.servicetool.service.root.domain.history.repository.HistoryRepository;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import ust.servicetool.service.root.domain.unit.repository.UnitDocumentRepository;
import ust.servicetool.service.root.domain.unit.service.UnitDocumentService;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckHistoryDto;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.unit.truck.service.TruckService;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.AuthorizedUserService;
import ust.servicetool.service.root.domain.user.service.UserEventProducer;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.domain.user.service.WorkerService;
import ust.servicetool.service.root.service.SecurityService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

@Transactional(propagation = Propagation.NOT_SUPPORTED)
class HistoryRollbackIT extends AbstractIntegrationTest {

    private static final String SERIAL_NUMBER = "HISTORY-ROLLBACK-TRUCK";
    private static final String NEW_MODEL_NAME = "HISTORY-ROLLBACK-MODEL";
    private static final String NEW_WORKER_EMAIL = "history.rollback@example.com";

    @Autowired
    private HistoryService historyService;
    @Autowired
    private TruckService truckService;
    @Autowired
    private WorkerService workerService;
    @Autowired
    private UserService userService;
    @Autowired
    private UnitDocumentService unitDocumentService;
    @Autowired
    private UnitDocumentRepository unitDocumentRepository;
    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private RegionRepository regionRepository;

    @MockitoSpyBean
    private HistoryRepository historyRepository;
    @MockitoBean
    private AuthorizedUserService authorizedUserService;
    @MockitoBean
    private SecurityService securityService;
    @MockitoBean
    private SecurityProvider securityProvider;
    @MockitoBean
    private UserEventProducer userEventProducer;

    private Region region;
    private Company company;
    private Location location;
    private Manufacturer manufacturer;
    private Model model;
    private EquipmentType equipmentType;
    private Worker worker;

    @BeforeEach
    void setUp() {
        region = regionRepository.save(createTestRegion(1, false));
        company = companyRepository.save(createTestCompany(1, false));
        location = locationRepository.save(createTestLocation(1, false, region, company));
        manufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        model = modelRepository.save(createTestModel(1, manufacturer, false));
        equipmentType = equipmentTypeRepository.save(createTestEquipmentType(1, UnitType.TRUCK, false));
        worker = workerRepository.save(createTestWorker(1, new ArrayList<>()));
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.of(worker));
    }

    @AfterEach
    void tearDown() {
        historyRepository.deleteAll();
        truckRepository.deleteAll(findCreatedTrucks());
        workerRepository.deleteAll(findCreatedWorkers());
        workerRepository.deleteById(worker.getId());
        equipmentTypeRepository.deleteById(equipmentType.getId());
        modelRepository.deleteById(model.getId());
        manufacturerRepository.deleteById(manufacturer.getId());
        locationRepository.deleteById(location.getId());
        companyRepository.deleteById(company.getId());
        regionRepository.deleteById(region.getId());
    }

    @Test
    void createTruck_shouldSaveTruckAndHistory_whenHistoryIsSaved() {
        truckService.create(buildTruckDto());

        assertThat(findCreatedTrucks()).hasSize(1);
        assertThat(historyRepository.findAll())
                .extracting(History::getAction)
                .containsExactly(HistoryAction.CREATE_TRUCK);
    }

    @Test
    void createTruck_shouldRollbackTruck_whenHistoryCannotBeSaved() {
        failHistorySaving();

        assertHistoryException(() -> truckService.create(buildTruckDto()));

        assertThat(findCreatedTrucks()).isEmpty();
        assertThat(historyRepository.findAll()).isEmpty();
    }

    @Test
    void createTruck_shouldRollbackNewModel_whenHistoryCannotBeSaved() {
        authenticate(Role.ROLE_ADMIN);
        failHistorySaving();
        var truckDto = buildTruckDto();
        truckDto.setModel(ModelDto.builder()
                .name(NEW_MODEL_NAME)
                .manufacturer(ManufacturerDto.builder().id(manufacturer.getId()).build())
                .build());

        assertHistoryException(() -> truckService.create(truckDto));

        assertThat(findCreatedTrucks()).isEmpty();
        assertThat(modelRepository.existsByNameIgnoreCaseAndManufacturerId(NEW_MODEL_NAME, manufacturer.getId()))
                .isFalse();
    }

    @Test
    void createDocument_shouldDeleteUploadedFile_whenHistoryCannotBeSaved() {
        var truck = createTestTruck(1, model, equipmentType, location, false);
        truck.setSerialNumber(SERIAL_NUMBER);
        var truckId = truckRepository.save(truck).getId();
        var file = new MockMultipartFile("file", "manual.pdf", "application/pdf", "content".getBytes());
        var documentDto = UnitDocumentDto.builder()
                .name("Manual")
                .build();
        when(fileStorageService.upload(any(), anyLong(), any(), any(), any())).thenReturn("uploaded-object");
        failHistorySaving();

        assertHistoryException(() -> unitDocumentService.create(truckId, file, documentDto));

        verify(fileStorageService).delete("uploaded-object");
        assertThat(unitDocumentRepository.findAll()).isEmpty();
    }

    @Test
    void createDocument_shouldKeepUploadedFile_whenTransactionIsCommitted() {
        var truck = createTestTruck(1, model, equipmentType, location, false);
        truck.setSerialNumber(SERIAL_NUMBER);
        var truckId = truckRepository.save(truck).getId();
        var file = new MockMultipartFile("file", "manual.pdf", "application/pdf", "content".getBytes());
        var documentDto = UnitDocumentDto.builder()
                .name("Manual")
                .build();
        when(fileStorageService.upload(any(), anyLong(), any(), any(), any())).thenReturn("uploaded-object");

        unitDocumentService.create(truckId, file, documentDto);

        verify(fileStorageService, never()).delete(any());
        assertThat(historyRepository.findAll())
                .extracting(History::getAction)
                .containsExactly(HistoryAction.CREATE_DOCUMENT_FOR_TRUCK);
        unitDocumentRepository.deleteAll();
    }

    @Test
    void createWorker_shouldRollbackWorkerAndNotCreateCredentials_whenHistoryCannotBeSaved() {
        failHistorySaving();

        assertHistoryException(() -> workerService.create(buildCreateWorkerDto()));

        assertThat(findCreatedWorkers()).isEmpty();
        verify(securityService, never()).createCredentials(any());
    }

    @Test
    void createWorker_shouldRollbackWorkerAndHistory_whenCredentialsCannotBeCreated() {
        doThrow(new IllegalStateException()).when(securityService).createCredentials(any());

        assertThatThrownBy(() -> workerService.create(buildCreateWorkerDto()))
                .isInstanceOf(IllegalStateException.class);

        assertThat(findCreatedWorkers()).isEmpty();
        assertThat(historyRepository.findAll()).isEmpty();
    }

    @Test
    void updateWorker_shouldRollbackWorkerAndNotUpdateCredentials_whenHistoryCannotBeSaved() {
        failHistorySaving();
        var workerDto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("Updated")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .credentials(UserCredentialsDto.builder().authEnabled(true).build())
                .build();

        assertHistoryException(() -> workerService.update(worker.getId(), workerDto));

        assertThat(findWorker().getFirstName()).isEqualTo(worker.getFirstName());
        verify(securityService, never()).updateCredentials(any());
        verify(userEventProducer, never()).publishUserUpdateEvent(any());
    }

    @Test
    void updateSettings_shouldRollbackUser_whenHistoryCannotBeSaved() {
        failHistorySaving();
        var settingsDto = UserSettingsDto.builder()
                .firstName("Updated")
                .lastName("Updated")
                .email("updated@example.com")
                .phone("444444444")
                .build();

        assertHistoryException(() -> userService.updateSettings(worker.getId(), settingsDto));

        assertThat(findWorker().getFirstName()).isEqualTo(worker.getFirstName());
    }

    @Test
    void updateUserAuthInfo_shouldSaveHistoryWithoutAuthor_whenThereIsNoAuthentication() {
        when(authorizedUserService.findAuthorizedUser()).thenReturn(Optional.empty());

        userService.updateUserAuthInfo(buildUserAuthUpdateDto());

        assertThat(findWorker().getAuthEnabled()).isTrue();
        assertThat(historyRepository.findAll())
                .singleElement()
                .satisfies(history -> {
                    assertThat(history.getEntityId()).isEqualTo(worker.getId());
                    assertThat(history.getEntityType()).isEqualTo(HistoryEntityType.WORKER);
                    assertThat(history.getAction()).isEqualTo(HistoryAction.UPDATE_WORKER);
                    assertThat(history.getCreatedByUser()).isNull();
                });
    }

    @Test
    void updateUserAuthInfo_shouldRollbackUser_whenHistoryCannotBeSaved() {
        failHistorySaving();

        assertHistoryException(() -> userService.updateUserAuthInfo(buildUserAuthUpdateDto()));

        assertThat(findWorker().getAuthEnabled()).isFalse();
    }

    @Test
    void createHistory_shouldThrowException_whenThereIsNoTransaction() {
        var historyDto = TruckHistoryDto.builder()
                .id(1L)
                .build();

        assertThatThrownBy(() -> historyService.createHistoryForNewEntity(historyDto, 1L, HistoryEntityType.TRUCK,
                HistoryAction.CREATE_TRUCK))
                .isInstanceOf(IllegalTransactionStateException.class);

        assertThat(historyRepository.findAll()).isEmpty();
    }

    private void failHistorySaving() {
        doThrow(new DataAccessResourceFailureException("History cannot be saved"))
                .when(historyRepository).save(any());
    }

    private void assertHistoryException(ThrowingCallable callable) {
        assertThatThrownBy(callable)
                .isInstanceOf(HistoryException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", HistoryExceptionCode.HISTORY_CANNOT_BE_SAVED)
                .hasCauseInstanceOf(DataAccessException.class);
    }

    private List<Truck> findCreatedTrucks() {
        return truckRepository.findAll().stream()
                .filter(truck -> SERIAL_NUMBER.equals(truck.getSerialNumber()))
                .toList();
    }

    private List<Worker> findCreatedWorkers() {
        return workerRepository.findAll().stream()
                .filter(createdWorker -> NEW_WORKER_EMAIL.equals(createdWorker.getEmail()))
                .toList();
    }

    private User findWorker() {
        return workerRepository.findById(worker.getId()).orElseThrow();
    }

    private TruckDto buildTruckDto() {
        return TruckDto.builder()
                .serialNumber(SERIAL_NUMBER)
                .yearOfProduction(2025)
                .description("Description")
                .operatingHours(1L)
                .model(ModelDto.builder().id(model.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(equipmentType.getId()).build())
                .location(LocationDto.builder().id(location.getId()).build())
                .build();
    }

    private CreateWorkerDto buildCreateWorkerDto() {
        return CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email(NEW_WORKER_EMAIL)
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .credentials(UserCredentialsDto.builder().authEnabled(true).build())
                .build();
    }

    private UserAuthUpdateDto buildUserAuthUpdateDto() {
        return UserAuthUpdateDto.builder()
                .userId(worker.getId())
                .authEnabled(true)
                .build();
    }

    private void authenticate(Role role) {
        var authentication = JwtAuthentication.builder()
                .userId(1L)
                .roles(Set.of(role))
                .authenticated(true)
                .build();
        when(securityProvider.fetchUserAuth()).thenReturn(authentication);
    }
}
