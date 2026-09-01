package ust.servicetool.service.root.domain.user.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.UserService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class WorkerServiceImplTest extends AbstractIntegrationTest {

    @Autowired
    private WorkerServiceImpl workerService;

    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private LocationRepository locationRepository;

    @MockitoBean
    private UserService userService;

    private Region firstRegion;
    private Region secondRegion;
    private Region thirdRegion;

    private Worker firstWorker;
    private Worker secondWorker;

    @BeforeEach
    void setUp() {
        workerRepository.deleteAll();
        locationRepository.deleteAll();
        regionRepository.deleteAll();

        firstRegion = regionRepository.save(createTestRegion(1, false));
        secondRegion = regionRepository.save(createTestRegion(2, false));
        thirdRegion = regionRepository.save(createTestRegion(3, false));

        firstWorker = createTestWorker(
                1,
                new ArrayList<>(List.of(firstRegion, secondRegion))
        );
        firstWorker.setFirstName("John");
        firstWorker.setLastName("Doe");
        firstWorker.setMiddleName("A");
        firstWorker.setEmail("john.doe@example.com");
        firstWorker.setPhone("111111111");
        firstWorker.setSex(Sex.MALE);
        firstWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)));
        firstWorker.setCurrentRole(Role.ROLE_SERVICE_MANAGER);
        firstWorker.setAuthEnabled(true);
        firstWorker = workerRepository.save(firstWorker);

        secondWorker = createTestWorker(
                2,
                new ArrayList<>(List.of(thirdRegion))
        );
        secondWorker.setFirstName("Jane");
        secondWorker.setLastName("Smith");
        secondWorker.setMiddleName("B");
        secondWorker.setEmail("jane.smith@example.com");
        secondWorker.setPhone("222222222");
        secondWorker.setSex(Sex.FEMALE);
        secondWorker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)));
        secondWorker.setCurrentRole(Role.ROLE_SERVICE_COORDINATOR);
        secondWorker.setAuthEnabled(false);
        secondWorker = workerRepository.save(secondWorker);
    }

    @AfterEach
    void tearDown() {
        workerRepository.deleteAll();
        locationRepository.deleteAll();
        regionRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnWorker_whenWorkerExists() {
        var result = workerService.findById(firstWorker.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(Worker::getId)
                .isEqualTo(firstWorker.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenWorkerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstWorker.getId(),
                secondWorker.getId()
        );

        assertThatThrownBy(() -> workerService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void findAll_shouldReturnAllWorkers_whenFilterIsEmpty() {
        var filter = WorkerFilter.builder()
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getWorkers())
                .hasSize(2)
                .extracting(WorkerDto::getId)
                .containsExactlyInAnyOrder(firstWorker.getId(), secondWorker.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByRegionIds() {
        var filter = WorkerFilter.builder()
                .regionIds(List.of(thirdRegion.getId()))
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
                .hasSize(1)
                .extracting(WorkerDto::getId)
                .containsExactly(secondWorker.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByRoles() {
        var filter = WorkerFilter.builder()
                .roles(List.of(Role.ROLE_SERVICE_MANAGER))
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
                .hasSize(1)
                .extracting(WorkerDto::getId)
                .containsExactly(firstWorker.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByEmail() {
        var filter = WorkerFilter.builder()
                .email("john")
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
                .hasSize(1)
                .extracting(WorkerDto::getId)
                .containsExactly(firstWorker.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterByPhone() {
        var filter = WorkerFilter.builder()
                .phone("222")
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
                .hasSize(1)
                .extracting(WorkerDto::getId)
                .containsExactly(secondWorker.getId());
    }

    @Test
    @Transactional
    void findAll_shouldFilterBySexes() {
        var filter = WorkerFilter.builder()
                .sexes(List.of(Sex.FEMALE))
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
                .hasSize(1)
                .extracting(WorkerDto::getId)
                .containsExactly(secondWorker.getId());
    }

    @Test
    void findAllByRoleAndRegionIds_shouldReturnMatchingWorkers() {
        var result = workerService.findAllByRoleAndRegionIds(
                Role.ROLE_SERVICE_MANAGER,
                List.of(firstRegion.getId(), thirdRegion.getId())
        );

        assertThat(result)
                .hasSize(1)
                .extracting(Worker::getId)
                .containsExactly(firstWorker.getId());
    }

    @Test
    void create_shouldCreateWorkerAndCredentials_whenAuthEnabled() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .middleName("C")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build(),
                        RegionDto.builder().id(secondRegion.getId()).build()
                )))
                .authEnabled(true)
                .sendMail(true)
                .login("created.worker")
                .password("secret")
                .generatePassword(false)
                .build();

        var created = workerService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(created.getLastName()).isEqualTo(dto.getLastName());
        assertThat(created.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(created.getEmail()).isEqualTo(dto.getEmail());
        assertThat(created.getPhone()).isEqualTo(dto.getPhone());
        assertThat(created.getSex()).isEqualTo(dto.getSex());
        assertThat(created.getRoles()).containsExactly(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getRegions())
                .extracting(Region::getId)
                .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());

        verify(userService).createCredentials(
                created,
                true,
                dto.getLogin(),
                dto.getPassword(),
                dto.getSendMail(),
                dto.getGeneratePassword()
        );
    }

    @Test
    void create_shouldCreateWorkerWithoutCredentials_whenAuthDisabled() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .middleName("C")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .authEnabled(false)
                .sendMail(false)
                .login(null)
                .password(null)
                .generatePassword(false)
                .build();

        var created = workerService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getRoles()).containsExactly(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);

        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    void create_shouldSetupCurrentRoleAutomatically_whenCurrentRoleIsNotSet() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .middleName("C")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR, Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .authEnabled(false)
                .sendMail(false)
                .generatePassword(false)
                .build();

        var created = workerService.create(dto);

        assertThat(created.getCurrentRole()).isEqualTo(
                new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR, Role.ROLE_SERVICE_MANAGER))
                        .stream()
                        .min(java.util.Comparator.comparingInt(Enum::ordinal))
                        .orElseThrow()
        );
    }

    @Test
    void create_shouldThrowException_whenRegionDoesNotExist() {
        var nonExistingRegionId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                thirdRegion.getId()
        );

        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .middleName("C")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(nonExistingRegionId).build())))
                .authEnabled(false)
                .sendMail(false)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(workerRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    void create_shouldThrowValidationException_whenRoleIsNotAllowedForWorker() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .middleName("C")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .authEnabled(false)
                .sendMail(false)
                .generatePassword(false)
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(ValidationException.class);

        assertThat(workerRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), anyBoolean(), any(), any(), any(), any());
    }

    @Test
    void create_shouldThrowValidationException_whenRolesContainInvalidRole() {
        var dto = CreateWorkerDto.builder()
                .firstName("Test")
                .lastName("Worker")
                .sex(Sex.MALE)
                .email("test@example.com")
                .phone("123456789")
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER, Role.ROLE_COMPANY_CONTACT_PERSON)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .authEnabled(false)
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    @Transactional
    void update_shouldUpdateWorker() {
        var id = firstWorker.getId();

        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(thirdRegion.getId()).build())))
                .build();

        var updated = workerService.update(id, dto);

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(updated.getLastName()).isEqualTo(dto.getLastName());
        assertThat(updated.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(updated.getEmail()).isEqualTo(dto.getEmail());
        assertThat(updated.getPhone()).isEqualTo(dto.getPhone());
        assertThat(updated.getSex()).isEqualTo(dto.getSex());
        assertThat(updated.getRoles()).containsExactly(Role.ROLE_SERVICE_COORDINATOR);
        assertThat(updated.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_COORDINATOR);
        assertThat(updated.getRegions())
                .extracting(Region::getId)
                .containsExactly(thirdRegion.getId());

        var persisted = workerRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(worker -> {
                    assertThat(worker.getFirstName()).isEqualTo(dto.getFirstName());
                    assertThat(worker.getLastName()).isEqualTo(dto.getLastName());
                    assertThat(worker.getMiddleName()).isEqualTo(dto.getMiddleName());
                    assertThat(worker.getEmail()).isEqualTo(dto.getEmail());
                    assertThat(worker.getPhone()).isEqualTo(dto.getPhone());
                    assertThat(worker.getSex()).isEqualTo(dto.getSex());
                    assertThat(worker.getRoles()).containsExactly(Role.ROLE_SERVICE_COORDINATOR);
                    assertThat(worker.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_COORDINATOR);
                    assertThat(worker.getRegions())
                            .extracting(Region::getId)
                            .containsExactly(thirdRegion.getId());
                });
    }

    @Test
    @Transactional
    void update_shouldKeepCurrentRole_whenItIsStillPresentInRoles() {
        var id = firstWorker.getId();

        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER, Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .build();

        var updated = workerService.update(id, dto);

        assertThat(updated.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);
    }

    @Test
    @Transactional
    void update_shouldThrowException_whenRegionDoesNotExist() {
        var nonExistingRegionId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                thirdRegion.getId()
        );

        var id = firstWorker.getId();

        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(nonExistingRegionId).build())))
                .build();

        assertThatThrownBy(() -> workerService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        var persisted = workerRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(worker -> {
                    assertThat(worker.getFirstName()).isEqualTo(firstWorker.getFirstName());
                    assertThat(worker.getLastName()).isEqualTo(firstWorker.getLastName());
                    assertThat(worker.getMiddleName()).isEqualTo(firstWorker.getMiddleName());
                    assertThat(worker.getEmail()).isEqualTo(firstWorker.getEmail());
                    assertThat(worker.getPhone()).isEqualTo(firstWorker.getPhone());
                    assertThat(worker.getSex()).isEqualTo(firstWorker.getSex());
                    assertThat(worker.getRoles()).isEqualTo(firstWorker.getRoles());
                    assertThat(worker.getCurrentRole()).isEqualTo(firstWorker.getCurrentRole());
                    assertThat(worker.getRegions())
                            .extracting(Region::getId)
                            .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());
                });
    }

    @Test
    @Transactional
    void update_shouldThrowValidationException_whenRoleIsNotAllowedForWorker() {
        var id = firstWorker.getId();

        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .middleName("UpdatedMiddle")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .build();

        assertThatThrownBy(() -> workerService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }
}
