package ust.servicetool.service.root.domain.general.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.exception.code.ManufacturerExceptionCode;
import ust.servicetool.service.root.domain.general.exception.code.ModelExceptionCode;
import ust.servicetool.service.root.domain.general.repository.ManufacturerRepository;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.general.datafactory.ManufacturerTestData.createTestManufacturer;
import static ust.servicetool.service.root.domain.general.datafactory.ModelTestData.createTestModel;

class ModelServiceImplIT extends AbstractIntegrationTest {

    private static final String NEW_NAME = "NEW MODEL";

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ModelServiceImpl modelService;

    @Autowired
    private ModelRepository modelRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @MockitoBean
    private SecurityProvider securityProvider;

    private Manufacturer truckManufacturer;
    private Manufacturer otherTruckManufacturer;
    private Manufacturer attachmentManufacturer;
    private Model truckModel;
    private Model otherTruckModel;

    @BeforeEach
    void setUp() {
        truckManufacturer = manufacturerRepository.save(createTestManufacturer(1, UnitType.TRUCK, false));
        otherTruckManufacturer = manufacturerRepository.save(createTestManufacturer(2, UnitType.TRUCK, false));
        attachmentManufacturer = manufacturerRepository.save(createTestManufacturer(3, UnitType.ATTACHMENT, false));
        truckModel = modelRepository.save(createTestModel(1, truckManufacturer, false));
        otherTruckModel = modelRepository.save(createTestModel(2, otherTruckManufacturer, false));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenModelDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(truckModel.getId(), otherTruckModel.getId());

        assertThatThrownBy(() -> modelService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_DOES_NOT_EXIST);
    }

    @Test
    void getForUnitTypeOrThrow_shouldReturnModel_whenManufacturerHasUnitType() {
        var model = modelService.getForUnitTypeOrThrow(truckModel.getId(), UnitType.TRUCK);

        assertThat(model.getId()).isEqualTo(truckModel.getId());
    }

    @Test
    void getForUnitTypeOrThrow_shouldThrowException_whenManufacturerHasOtherUnitType() {
        assertThatThrownBy(() -> modelService.getForUnitTypeOrThrow(truckModel.getId(), UnitType.ATTACHMENT))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_IS_NOT_FOR_UNIT_TYPE);
    }

    @Test
    void getOrCreateForUnitType_shouldReturnExistingModel_whenIdIsGiven() {
        authenticate(Role.ROLE_SERVICE_COORDINATOR);
        var dto = ModelDto.builder().id(truckModel.getId()).build();

        var model = modelService.getOrCreateForUnitType(dto, UnitType.TRUCK);

        assertThat(model.getId()).isEqualTo(truckModel.getId());
        assertThat(modelRepository.count()).isEqualTo(2);
    }

    @Test
    void getOrCreateForUnitType_shouldCreateModel_whenAdminGivesNoId() {
        authenticate(Role.ROLE_ADMIN);

        var created = modelService.getOrCreateForUnitType(modelDto(NEW_NAME, truckManufacturer), UnitType.TRUCK);
        entityManager.flush();
        entityManager.clear();

        var saved = modelRepository.findById(created.getId()).orElseThrow();
        assertThat(saved.getName()).isEqualTo(NEW_NAME);
        assertThat(saved.getDescription()).isEqualTo("Description");
        assertThat(saved.getDeleted()).isFalse();
        assertThat(saved.getManufacturer().getId()).isEqualTo(truckManufacturer.getId());
    }

    @Test
    void getOrCreateForUnitType_shouldThrowAccessException_whenCoordinatorGivesNoId() {
        authenticate(Role.ROLE_SERVICE_COORDINATOR);
        var dto = modelDto(NEW_NAME, truckManufacturer);

        assertThatThrownBy(() -> modelService.getOrCreateForUnitType(dto, UnitType.TRUCK))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
        assertThat(modelRepository.count()).isEqualTo(2);
    }

    @Test
    void getOrCreateForUnitType_shouldThrowException_whenNewModelNameExists() {
        authenticate(Role.ROLE_ADMIN);
        var dto = modelDto(truckModel.getName().toLowerCase(), truckManufacturer);

        assertThatThrownBy(() -> modelService.getOrCreateForUnitType(dto, UnitType.TRUCK))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_WITH_NAME_ALREADY_EXISTS);
    }

    @Test
    void getOrCreateForUnitType_shouldThrowException_whenNewModelIsForOtherUnitType() {
        authenticate(Role.ROLE_ADMIN);
        var dto = modelDto(NEW_NAME, attachmentManufacturer);

        assertThatThrownBy(() -> modelService.getOrCreateForUnitType(dto, UnitType.TRUCK))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_IS_NOT_FOR_UNIT_TYPE);
        assertThat(modelRepository.count()).isEqualTo(2);
    }

    @Test
    void create_shouldSaveNotDeletedModelOfManufacturer_whenNameIsFree() {
        var created = modelService.create(modelDto(NEW_NAME, truckManufacturer));
        entityManager.flush();
        entityManager.clear();

        var saved = modelRepository.findById(created.getId()).orElseThrow();
        assertThat(saved.getName()).isEqualTo(NEW_NAME);
        assertThat(saved.getDescription()).isEqualTo("Description");
        assertThat(saved.getDeleted()).isFalse();
        assertThat(saved.getManufacturer().getId()).isEqualTo(truckManufacturer.getId());
    }

    @Test
    void create_shouldSaveModel_whenSameNameBelongsToAnotherManufacturer() {
        var created = modelService.create(modelDto(truckModel.getName(), otherTruckManufacturer));

        assertThat(created.getId()).isNotNull();
    }

    @Test
    void create_shouldThrowException_whenNameExistsForManufacturerIgnoringCase() {
        var dto = modelDto(truckModel.getName().toLowerCase(), truckManufacturer);

        assertThatThrownBy(() -> modelService.create(dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_WITH_NAME_ALREADY_EXISTS);
    }

    @Test
    void create_shouldThrowException_whenManufacturerDoesNotExist() {
        var manufacturer = Manufacturer.builder().id(GenerationUtils.generateRandomPositiveLongNotIn(
                truckManufacturer.getId(), otherTruckManufacturer.getId(), attachmentManufacturer.getId())).build();
        var dto = modelDto(NEW_NAME, manufacturer);

        assertThatThrownBy(() -> modelService.create(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ManufacturerExceptionCode.MANUFACTURER_DOES_NOT_EXIST);
    }

    @Test
    void update_shouldChangeNameDescriptionAndManufacturer_whenManufacturerHasSameUnitType() {
        modelService.update(truckModel.getId(), modelDto(NEW_NAME, otherTruckManufacturer));
        entityManager.flush();
        entityManager.clear();

        var saved = modelRepository.findById(truckModel.getId()).orElseThrow();
        assertThat(saved.getName()).isEqualTo(NEW_NAME);
        assertThat(saved.getDescription()).isEqualTo("Description");
        assertThat(saved.getManufacturer().getId()).isEqualTo(otherTruckManufacturer.getId());
    }

    @Test
    void update_shouldKeepModel_whenOnlyCaseOfOwnNameChanges() {
        var name = truckModel.getName().toLowerCase();

        var updated = modelService.update(truckModel.getId(), modelDto(name, truckManufacturer));

        assertThat(updated.getName()).isEqualTo(name);
    }

    @Test
    void update_shouldThrowException_whenNameExistsForTargetManufacturer() {
        var dto = modelDto(otherTruckModel.getName(), otherTruckManufacturer);

        assertThatThrownBy(() -> modelService.update(truckModel.getId(), dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ModelExceptionCode.MODEL_WITH_NAME_ALREADY_EXISTS);
    }

    @Test
    void update_shouldThrowException_whenManufacturerHasOtherUnitType() {
        var dto = modelDto(NEW_NAME, attachmentManufacturer);

        assertThatThrownBy(() -> modelService.update(truckModel.getId(), dto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        ModelExceptionCode.MODEL_MANUFACTURER_UNIT_TYPE_CANNOT_BE_CHANGED);
    }

    @Test
    void delete_shouldMarkModelAsDeleted_whenModelExists() {
        modelService.delete(truckModel.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(modelRepository.findById(truckModel.getId()).orElseThrow().getDeleted()).isTrue();
        assertThat(modelService.findAll()).extracting(Model::getId).doesNotContain(truckModel.getId());
    }

    private static ModelDto modelDto(String name, Manufacturer manufacturer) {
        return ModelDto.builder()
                .name(name)
                .description("Description")
                .manufacturer(ManufacturerDto.builder().id(manufacturer.getId()).build())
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
