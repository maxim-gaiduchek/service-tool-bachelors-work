package ust.servicetool.service.root.domain.unit.attachment.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.company.repository.CompanyRepository;
import ust.servicetool.service.root.domain.contract.UnitOwnershipType;
import ust.servicetool.service.root.domain.contract.repository.ContractRepository;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.exception.code.ModelExceptionCode;
import ust.servicetool.service.root.domain.general.repository.EquipmentTypeRepository;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.history.HistoryAction;
import ust.servicetool.service.root.domain.history.HistoryEntityType;
import ust.servicetool.service.root.domain.history.service.HistoryService;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.unit.UnitType;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.filter.AttachmentFilter;
import ust.servicetool.service.root.domain.unit.attachment.repository.AttachmentRepository;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.repository.TruckRepository;
import ust.servicetool.service.root.domain.user.Worker;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.company.datafactory.CompanyTestData.createTestCompany;
import static ust.servicetool.service.root.domain.contract.datafactory.ContractTestData.createTestContract;
import static ust.servicetool.service.root.domain.general.datafactory.EquipmentTypeTestData.createTestEquipmentType;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;
import static ust.servicetool.service.root.domain.location.datafactory.LocationTestData.createTestLocation;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.unit.attachment.datafactory.AttachmentTestData.createTestAttachment;
import static ust.servicetool.service.root.domain.unit.truck.datafactory.TruckTestData.createTestTruck;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class AttachmentServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private AttachmentServiceImpl attachmentService;

    @Autowired
    private AttachmentRepository attachmentRepository;
    @Autowired
    private TruckRepository truckRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ModelRepository modelRepository;
    @Autowired
    private EquipmentTypeRepository equipmentTypeRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private SecurityProvider securityProvider;

    @MockitoBean
    private AuthorizedUserService authorizedUserService;

    @MockitoBean
    private HistoryService historyService;

    private Manufacturer firstManufacturer;
    private Manufacturer secondManufacturer;
    private Model firstModel;
    private Model secondModel;
    private Model otherTypeModel;

    private EquipmentType firstEquipmentType;
    private EquipmentType secondEquipmentType;

    private Truck firstTruck;
    private Truck secondTruck;

    private Attachment firstAttachment;
    private Attachment secondAttachment;

    private Worker adminWorker;

    private Location firstLocation;
    private Location secondLocation;

    @BeforeEach
    void setUp() {
        contractRepository.deleteAll();
        attachmentRepository.deleteAll();
        truckRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();

        entityManager.flush();
        entityManager.clear();

        var firstRegion = regionRepository.save(createTestRegion(1, false));
        var secondRegion = regionRepository.save(createTestRegion(2, false));

        var firstCompany = companyRepository.save(createTestCompany(1, false));

        firstLocation = locationRepository.save(
                createTestLocation(1, false, firstRegion, firstCompany)
        );

        secondLocation = locationRepository.save(
                createTestLocation(2, false, secondRegion, firstCompany)
        );

        firstManufacturer = manufacturerRepository.save(
                createTestManufacturer(1, UnitType.ATTACHMENT, false)
        );
        secondManufacturer = manufacturerRepository.save(
                createTestManufacturer(2, UnitType.ATTACHMENT, false)
        );
        firstModel = modelRepository.save(createTestModel(1, firstManufacturer, false));
        secondModel = modelRepository.save(createTestModel(2, secondManufacturer, false));

        firstEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(1, UnitType.ATTACHMENT, false)
        );
        secondEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(2, UnitType.ATTACHMENT, false)
        );

        var truckManufacturer = manufacturerRepository.save(
                createTestManufacturer(3, UnitType.TRUCK, false)
        );
        otherTypeModel = modelRepository.save(createTestModel(3, truckManufacturer, false));
        var truckEquipmentType = equipmentTypeRepository.save(
                createTestEquipmentType(3, UnitType.TRUCK, false)
        );

        firstTruck = truckRepository.save(
                createTestTruck(
                        1,
                        otherTypeModel,
                        truckEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondTruck = truckRepository.save(
                createTestTruck(
                        2,
                        otherTypeModel,
                        truckEquipmentType,
                        secondLocation,
                        false
                )
        );

        firstAttachment = attachmentRepository.save(
                createTestAttachment(
                        1,
                        firstModel,
                        firstEquipmentType,
                        firstLocation,
                        false
                )
        );

        secondAttachment = attachmentRepository.save(
                createTestAttachment(
                        2,
                        secondModel,
                        secondEquipmentType,
                        secondLocation,
                        false
                )
        );

        firstTruck.getAttachments().clear();
        firstTruck.getAttachments().add(firstAttachment);

        secondTruck.getAttachments().clear();
        secondTruck.getAttachments().add(secondAttachment);

        firstTruck = truckRepository.save(firstTruck);
        secondTruck = truckRepository.save(secondTruck);

        adminWorker = createTestWorker(1, new ArrayList<>(List.of(firstRegion)));
        adminWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        adminWorker.setCurrentRole(Role.ROLE_ADMIN);
        adminWorker = workerRepository.save(adminWorker);

        entityManager.flush();
        entityManager.clear();

        firstTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        secondTruck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        firstAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        secondAttachment = attachmentRepository.findById(secondAttachment.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        contractRepository.save(
                createTestContract(
                        1,
                        UnitOwnershipType.SALE,
                        LocalDate.now().minusDays(20),
                        null,
                        firstCompany
                )
        );

        entityManager.flush();
        entityManager.clear();

        firstTruck = truckRepository.findById(firstTruck.getId()).orElseThrow();
        secondTruck = truckRepository.findById(secondTruck.getId()).orElseThrow();
        firstAttachment = attachmentRepository.findById(firstAttachment.getId()).orElseThrow();
        secondAttachment = attachmentRepository.findById(secondAttachment.getId()).orElseThrow();
        adminWorker = workerRepository.findById(adminWorker.getId()).orElseThrow();

        reset(historyService, authorizedUserService);
        when(authorizedUserService.getAuthorizedUser()).thenReturn(adminWorker);
    }

    @AfterEach
    void tearDown() {
        entityManager.clear();

        contractRepository.deleteAll();
        attachmentRepository.deleteAll();
        truckRepository.deleteAll();
        locationRepository.deleteAll();
        companyRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
        equipmentTypeRepository.deleteAll();
        modelRepository.deleteAll();
        manufacturerRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnAttachment_whenEntityExists() {
        var result = attachmentService.findById(firstAttachment.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Attachment::getId)
                .isEqualTo(firstAttachment.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstAttachment.getId(),
                secondAttachment.getId()
        );

        assertThatThrownBy(() -> attachmentService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getAllByIdsOrThrow_shouldReturnAllEntities_whenAllIdsExist() {
        var ids = List.of(firstAttachment.getId(), secondAttachment.getId());

        var result = attachmentService.getAllByIdsOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Attachment::getId)
                .containsExactlyInAnyOrder(firstAttachment.getId(), secondAttachment.getId());
    }

    @Test
    void getAllByIdsOrThrow_shouldThrowException_whenSomeIdDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstAttachment.getId(),
                secondAttachment.getId()
        );
        var ids = List.of(firstAttachment.getId(), nonExistingId);

        assertThatThrownBy(() -> attachmentService.getAllByIdsOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnAllAttachments_whenFilterIsEmpty() {
        var filter = AttachmentFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getNumber()).isZero();
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterBySerialNumber() {
        var filter = AttachmentFilter.builder()
                .serialNumber("ATTACHMENT-SERIAL")
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(2L);
        assertThat(result.getContent())
                .hasSize(2)
                .extracting(Attachment::getId)
                .containsExactly(secondAttachment.getId(), firstAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByModel() {
        var filter = AttachmentFilter.builder()
                .model(secondModel.getName().toLowerCase())
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(secondAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMin() {
        var filter = AttachmentFilter.builder()
                .yearOfProductionMin(secondAttachment.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(secondAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByYearOfProductionMax() {
        var filter = AttachmentFilter.builder()
                .yearOfProductionMax(firstAttachment.getYearOfProduction())
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(firstAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByModelIds() {
        var filter = AttachmentFilter.builder()
                .modelIds(List.of(secondModel.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(secondAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByManufacturerIds() {
        var filter = AttachmentFilter.builder()
                .manufacturerIds(List.of(firstManufacturer.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(firstAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByEquipmentTypeIds() {
        var filter = AttachmentFilter.builder()
                .equipmentTypeIds(List.of(secondEquipmentType.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(secondAttachment.getId());
    }

    @Test
    void findAll_shouldFilterByTruckIds() {
        var filter = AttachmentFilter.builder()
                .truckIds(List.of(firstTruck.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = attachmentService.findAll(filter);

        assertThat(result.getTotalElements()).isEqualTo(1L);
        assertThat(result.getContent())
                .hasSize(1)
                .extracting(Attachment::getId)
                .containsExactly(firstAttachment.getId());
    }

    @Test
    void create_shouldCreateAttachment_andWriteHistory() {
        var dto = AttachmentDto.builder()
                .serialNumber("NEW-ATTACHMENT-1")
                .yearOfProduction(2025)
                .description("New attachment")
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var created = attachmentService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDeleted()).isFalse();
        assertThat(created.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(created.getManufacturer().getId()).isEqualTo(firstManufacturer.getId());
        assertThat(created.getEquipmentType().getId()).isEqualTo(firstEquipmentType.getId());
        assertThat(created.getLocation().getId()).isEqualTo(firstLocation.getId());

        verify(historyService).createHistoryForNewEntity(any(), eq(created.getId()),
                eq(HistoryEntityType.ATTACHMENT), eq(HistoryAction.CREATE_ATTACHMENT));
    }

    @Test
    void create_shouldThrowException_whenModelDoesNotExist() {
        var nonExistingModelId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstModel.getId(),
                secondModel.getId(),
                otherTypeModel.getId()
        );

        var dto = AttachmentDto.builder()
                .serialNumber("NEW-ATTACHMENT-1")
                .yearOfProduction(2025)
                .description("New attachment")
                .model(ModelDto.builder().id(nonExistingModelId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> attachmentService.create(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_DOES_NOT_EXIST);
    }

    @Test
    void create_shouldCreateModel_whenModelHasNoId() {
        authenticate(Role.ROLE_ADMIN);
        var dto = AttachmentDto.builder()
                .serialNumber("NEW-ATTACHMENT-1")
                .yearOfProduction(2025)
                .description("New attachment")
                .model(ModelDto.builder()
                        .name("NEW MODEL")
                        .manufacturer(ManufacturerDto.builder().id(secondManufacturer.getId()).build())
                        .build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        var created = attachmentService.create(dto);
        entityManager.flush();
        entityManager.clear();

        var saved = attachmentRepository.findById(created.getId()).orElseThrow();
        assertThat(saved.getModel().getName()).isEqualTo("NEW MODEL");
        assertThat(saved.getManufacturer().getId()).isEqualTo(secondManufacturer.getId());
    }

    @Test
    void create_shouldThrowValidationException_whenModelIsForAnotherUnitType() {
        var dto = AttachmentDto.builder()
                .serialNumber("NEW-ATTACHMENT-1")
                .yearOfProduction(2025)
                .description("New attachment")
                .model(ModelDto.builder().id(otherTypeModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> attachmentService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_IS_NOT_FOR_UNIT_TYPE);
    }

    @Test
    void create_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var dto = AttachmentDto.builder()
                .serialNumber("NEW-ATTACHMENT-1")
                .yearOfProduction(2025)
                .description("New attachment")
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> attachmentService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateAttachment_andWriteHistory() {
        var id = firstAttachment.getId();

        var dto = AttachmentDto.builder()
                .id(id)
                .serialNumber("UPDATED-ATTACHMENT-1")
                .yearOfProduction(2030)
                .description("Updated attachment")
                .model(ModelDto.builder().id(secondModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(secondEquipmentType.getId()).build())
                .location(LocationDto.builder().id(secondLocation.getId()).build())
                .build();

        var updated = attachmentService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getSerialNumber()).isEqualTo(dto.getSerialNumber());
        assertThat(updated.getModel().getId()).isEqualTo(secondModel.getId());
        assertThat(updated.getYearOfProduction()).isEqualTo(dto.getYearOfProduction());
        assertThat(updated.getDescription()).isEqualTo(dto.getDescription());
        assertThat(updated.getManufacturer().getId()).isEqualTo(secondManufacturer.getId());
        assertThat(updated.getEquipmentType().getId()).isEqualTo(secondEquipmentType.getId());
        assertThat(updated.getLocation().getId()).isEqualTo(secondLocation.getId());

        verify(historyService).createHistoryForUpdatedEntity(any(), any(), eq(id),
                eq(HistoryEntityType.ATTACHMENT), eq(HistoryAction.UPDATE_ATTACHMENT));
    }

    @Test
    void update_shouldThrowException_whenModelDoesNotExist() {
        var nonExistingModelId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstModel.getId(),
                secondModel.getId(),
                otherTypeModel.getId()
        );

        var id = firstAttachment.getId();

        var dto = AttachmentDto.builder()
                .id(id)
                .serialNumber("UPDATED-ATTACHMENT-1")
                .yearOfProduction(2030)
                .description("Updated attachment")
                .model(ModelDto.builder().id(nonExistingModelId).build())
                .equipmentType(EquipmentTypeDto.builder().id(firstEquipmentType.getId()).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> attachmentService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldThrowException_whenEquipmentTypeDoesNotExist() {
        var nonExistingEquipmentTypeId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstEquipmentType.getId(),
                secondEquipmentType.getId()
        );

        var id = firstAttachment.getId();

        var dto = AttachmentDto.builder()
                .id(id)
                .serialNumber("UPDATED-ATTACHMENT-1")
                .yearOfProduction(2030)
                .description("Updated attachment")
                .model(ModelDto.builder().id(firstModel.getId()).build())
                .equipmentType(EquipmentTypeDto.builder().id(nonExistingEquipmentTypeId).build())
                .location(LocationDto.builder().id(firstLocation.getId()).build())
                .build();

        assertThatThrownBy(() -> attachmentService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_shouldSoftDeleteAttachment_andWriteHistory() {
        var id = firstAttachment.getId();

        attachmentService.delete(id);

        var deleted = attachmentRepository.findById(id);

        assertThat(deleted)
                .isPresent()
                .get()
                .satisfies(attachment -> assertThat(attachment.getDeleted()).isTrue());

        verify(historyService).createHistoryForDeletedEntity(any(), any(), eq(id),
                eq(HistoryEntityType.ATTACHMENT), eq(HistoryAction.DELETE_ATTACHMENT));
    }

    @Test
    void delete_shouldThrowException_whenEntityDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstAttachment.getId(),
                secondAttachment.getId()
        );

        assertThatThrownBy(() -> attachmentService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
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
