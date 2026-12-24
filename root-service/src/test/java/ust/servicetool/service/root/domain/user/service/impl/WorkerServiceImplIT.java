package ust.servicetool.service.root.domain.user.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.repository.LocationRepository;
import ust.servicetool.service.root.domain.location.repository.RegionRepository;
import ust.servicetool.service.root.domain.user.Sex;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerHistoryDto;
import ust.servicetool.service.root.domain.user.exception.code.UserExceptionCode;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;
import ust.servicetool.service.root.domain.user.mapper.WorkerMapper;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.location.datafactory.RegionTestData.createTestRegion;
import static ust.servicetool.service.root.domain.user.datafactory.WorkerTestData.createTestWorker;

class WorkerServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private WorkerServiceImpl workerService;

    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private RegionRepository regionRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private WorkerMapper workerMapper;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserHistoryService userHistoryService;
    @MockitoBean
    private SecurityProvider securityProvider;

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

        firstWorker = createTestWorker(1, new ArrayList<>(List.of(firstRegion, secondRegion)));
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

        secondWorker = createTestWorker(2, new ArrayList<>(List.of(thirdRegion)));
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
    void findById_shouldReturnEmpty_whenWorkerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstWorker.getId(),
                secondWorker.getId()
        );

        assertThat(workerService.findById(nonExistingId)).isEmpty();
    }

    @Test
    void getByIdOrThrow_shouldReturnWorker_whenWorkerExists() {
        var result = workerService.getByIdOrThrow(firstWorker.getId());

        assertThat(result.getId()).isEqualTo(firstWorker.getId());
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
    void findAll_shouldReturnEmptyResult_whenNoWorkersMatch() {
        var filter = WorkerFilter.builder()
                .email("missing@example.com")
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isZero();
        assertThat(result.getWorkers()).isEmpty();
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
    void findAll_shouldReturnWorkerOnce_whenSeveralRegionsAndRolesMatchFilterAndSort() {
        var worker = workerRepository.findById(firstWorker.getId()).orElseThrow();
        worker.setRoles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER, Role.ROLE_SERVICE_COORDINATOR)));
        workerRepository.saveAndFlush(worker);

        for (var sortBy : List.of("region", "role")) {
            var filter = WorkerFilter.builder()
                    .regionIds(List.of(firstRegion.getId(), secondRegion.getId()))
                    .roles(List.of(Role.ROLE_SERVICE_MANAGER, Role.ROLE_SERVICE_COORDINATOR))
                    .sortBy(sortBy)
                    .page(1)
                    .pageSize(20)
                    .build();

            var result = workerService.findAll(filter);

            assertThat(result.getTotalMatches()).isEqualTo(1L);
            assertThat(result.getWorkers())
                    .extracting(WorkerDto::getId)
                    .containsExactly(firstWorker.getId());
        }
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
    void findAll_shouldFilterByEmailIgnoringCase() {
        var filter = WorkerFilter.builder()
                .email("JOHN")
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getTotalMatches()).isEqualTo(1L);
        assertThat(result.getWorkers())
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
    @Transactional
    void findAll_shouldApplyPagination() {
        var filter = WorkerFilter.builder()
                .page(2)
                .pageSize(1)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getCurrentPage()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getTotalMatches()).isEqualTo(2L);
        assertThat(result.getWorkers()).hasSize(1);
    }

    @Test
    @Transactional
    void findAll_shouldSortByEmailAscending() {
        var filter = WorkerFilter.builder()
                .page(1)
                .pageSize(20)
                .sortBy("email")
                .sortDirection("ASC")
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getWorkers())
                .extracting(WorkerDto::getEmail)
                .containsExactly("jane.smith@example.com", "john.doe@example.com");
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
    void findAllByRoleAndRegionIds_shouldReturnEmptyList_whenNoWorkersMatch() {
        var result = workerService.findAllByRoleAndRegionIds(
                Role.ROLE_ADMIN,
                List.of(firstRegion.getId(), secondRegion.getId(), thirdRegion.getId())
        );

        assertThat(result).isEmpty();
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
                .credentials(ust.servicetool.common.security.domain.user.dto.UserCredentialsDto.builder()
                        .authEnabled(true)
                        .login("created.worker")
                        .password("secret")
                        .sendMail(true)
                        .generatePassword(false)
                        .build())
                .build();

        var created = workerService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(created.getLastName()).isEqualTo(dto.getLastName());
        assertThat(created.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(created.getEmail()).isEqualTo(dto.getEmail());
        assertThat(created.getPhone()).isEqualTo(dto.getPhone());
        assertThat(created.getSex()).isEqualTo(dto.getSex());
        assertThat(created.getAuthEnabled()).isTrue();
        assertThat(created.getRoles()).containsExactly(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getRegions())
                .extracting(Region::getId)
                .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());

        verify(userService).createCredentials(created, dto.getCredentials());
        verify(userHistoryService).createHistoryForNewUser(created);
    }

    @Test
    void create_shouldCreateWorkerWithoutCredentials_whenAuthDisabled() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        var created = workerService.create(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getAuthEnabled()).isFalse();
        assertThat(created.getRoles()).containsExactly(Role.ROLE_SERVICE_MANAGER);
        assertThat(created.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);
    }

    @Test
    void create_shouldSetupCurrentRoleAutomatically_whenCurrentRoleIsNotSet() {
        var roles = new HashSet<>(Set.of(
                Role.ROLE_SERVICE_COORDINATOR,
                Role.ROLE_SERVICE_MANAGER
        ));
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(roles)
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        var created = workerService.create(dto);

        assertThat(created.getCurrentRole())
                .isEqualTo(roles.stream()
                        .min(Comparator.comparingInt(Enum::ordinal))
                        .orElseThrow());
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
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(nonExistingRegionId).build()
                )))
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(workerRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void create_shouldThrowValidationException_whenRoleIsNotAllowedForWorker() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(ValidationException.class);

        assertThat(workerRepository.findAll()).hasSize(2);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void create_shouldThrowValidationException_whenRolesContainInvalidRole() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(
                        Role.ROLE_SERVICE_MANAGER,
                        Role.ROLE_COMPANY_CONTACT_PERSON
                )))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(ValidationException.class);

        assertThat(workerRepository.findAll()).hasSize(2);
    }

    @Test
    void create_shouldThrowException_whenRolesAreEmpty() {
        var dto = CreateWorkerDto.builder()
                .firstName("Created")
                .lastName("Worker")
                .email("created.worker@example.com")
                .phone("333333333")
                .sex(Sex.MALE)
                .roles(new HashSet<>())
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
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
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(thirdRegion.getId()).build()
                )))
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

        assertThat(workerRepository.findById(id))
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
    void update_shouldWriteHistoryWithStateBeforeUpdate() {
        when(userHistoryService.toHistoryDto(any()))
                .thenAnswer(invocation -> workerMapper.toHistoryDto(invocation.getArgument(0)));
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(thirdRegion.getId()).build()
                )))
                .build();

        var updated = workerService.update(firstWorker.getId(), dto);

        var captor = ArgumentCaptor.forClass(BaseEntityHistoryDto.class);
        verify(userHistoryService).createHistoryForUpdatedUser(captor.capture(), eq(updated));
        assertThat(captor.getValue())
                .isInstanceOfSatisfying(WorkerHistoryDto.class, oldWorkerHistoryDto -> {
                    assertThat(oldWorkerHistoryDto.getFirstName()).isEqualTo("John");
                    assertThat(oldWorkerHistoryDto.getRoles()).containsExactly(Role.ROLE_SERVICE_MANAGER);
                    assertThat(oldWorkerHistoryDto.getRegions())
                            .extracting("id")
                            .containsExactly(firstRegion.getId(), secondRegion.getId());
                });
    }

    @Test
    @Transactional
    void update_shouldKeepCurrentRole_whenItIsStillPresentInRoles() {
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(
                        Role.ROLE_SERVICE_MANAGER,
                        Role.ROLE_SERVICE_COORDINATOR
                )))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        var updated = workerService.update(firstWorker.getId(), dto);

        assertThat(updated.getCurrentRole()).isEqualTo(Role.ROLE_SERVICE_MANAGER);
    }

    @Test
    void update_shouldThrowException_whenWorkerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstWorker.getId(),
                secondWorker.getId()
        );
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> workerService.update(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void update_shouldThrowException_whenRegionDoesNotExist() {
        var nonExistingRegionId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstRegion.getId(),
                secondRegion.getId(),
                thirdRegion.getId()
        );
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(nonExistingRegionId).build()
                )))
                .build();
        var id = firstWorker.getId();

        assertThatThrownBy(() -> workerService.update(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        assertThat(workerRepository.findById(firstWorker.getId()))
                .isPresent()
                .get()
                .satisfies(worker -> {
                    assertThat(worker.getFirstName()).isEqualTo(firstWorker.getFirstName());
                    assertThat(worker.getLastName()).isEqualTo(firstWorker.getLastName());
                    assertThat(worker.getEmail()).isEqualTo(firstWorker.getEmail());
                    assertThat(worker.getRoles()).isEqualTo(firstWorker.getRoles());
                    assertThat(worker.getCurrentRole()).isEqualTo(firstWorker.getCurrentRole());
                    assertThat(worker.getRegions())
                            .extracting(Region::getId)
                            .containsExactlyInAnyOrder(firstRegion.getId(), secondRegion.getId());
                });
    }

    @Test
    void update_shouldThrowValidationException_whenRoleIsNotAllowedForWorker() {
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_COMPANY_CONTACT_PERSON)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();
        var id = firstWorker.getId();

        assertThatThrownBy(() -> workerService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldThrowException_whenRolesAreEmpty() {
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>())
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();
        var id = firstWorker.getId();

        assertThatThrownBy(() -> workerService.update(id, dto))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void update_shouldUpdateCredentials_whenCredentialsAreProvided() {
        var credentials = ust.servicetool.common.security.domain.user.dto.UserCredentialsDto.builder()
                .authEnabled(true)
                .login("updated.worker")
                .password("secret")
                .sendMail(false)
                .generatePassword(false)
                .build();
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .credentials(credentials)
                .build();

        var updated = workerService.update(firstWorker.getId(), dto);

        assertThat(updated.getAuthEnabled()).isTrue();
        verify(userService).updateCredentials(updated, credentials, true);
        verify(userService).publishUserUpdate(updated);
    }

    @Test
    void update_shouldPublishUserUpdate_whenWorkerIsUpdated() {
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        var updated = workerService.update(firstWorker.getId(), dto);

        verify(userService).publishUserUpdate(updated);
    }

    @Test
    @Transactional
    void findAll_shouldFilterByDeleted() {
        markDeleted(secondWorker);
        var filter = WorkerFilter.builder()
                .deleted(false)
                .page(1)
                .pageSize(20)
                .build();

        var result = workerService.findAll(filter);

        assertThat(result.getWorkers())
                .extracting(WorkerDto::getId)
                .containsExactly(firstWorker.getId());
    }

    @Test
    void findAllByRoleAndRegionIds_shouldNotReturnDeletedWorkers() {
        markDeleted(firstWorker);

        var result = workerService.findAllByRoleAndRegionIds(
                Role.ROLE_SERVICE_MANAGER,
                List.of(firstRegion.getId(), thirdRegion.getId())
        );

        assertThat(result).isEmpty();
    }

    @Test
    void update_shouldThrowStateConflictException_whenWorkerIsDeleted() {
        doThrow(new StateConflictException(UserExceptionCode.USER_IS_DELETED))
                .when(userService).checkIsNotDeleted(any());
        var dto = UpdateWorkerDto.builder()
                .firstName("Updated")
                .lastName("UpdatedLast")
                .email("updated@example.com")
                .phone("444444444")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(
                        RegionDto.builder().id(firstRegion.getId()).build()
                )))
                .build();

        assertThatThrownBy(() -> workerService.update(firstWorker.getId(), dto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);
        entityManager.flush();
        entityManager.clear();

        assertThat(workerRepository.findById(firstWorker.getId()))
                .isPresent()
                .get()
                .extracting(Worker::getFirstName)
                .isEqualTo("John");
        verify(userService, never()).publishUserUpdate(any(Worker.class));
        verify(userHistoryService, never()).createHistoryForUpdatedUser(any(), any());
    }

    @Test
    void delete_shouldDeleteWorkerThroughUserService() {
        workerService.delete(firstWorker.getId());

        verify(userService).delete(argThat(user -> firstWorker.getId().equals(user.getId())));
        verify(userHistoryService).createHistoryForDeletedUser(any(),
                argThat(user -> firstWorker.getId().equals(user.getId())));
    }

    @Test
    void delete_shouldThrowException_whenWorkerDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstWorker.getId(),
                secondWorker.getId()
        );

        assertThatThrownBy(() -> workerService.delete(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
        verify(userService, never()).delete(any());
        verify(userHistoryService, never()).createHistoryForDeletedUser(any(), any());
    }

    @Test
    void create_shouldThrowAccessException_whenNonAdminGrantsAdminRole() {
        authorize(firstWorker.getId(), Role.ROLE_SERVICE_MANAGER);
        var dto = CreateWorkerDto.builder()
                .firstName("Admin")
                .lastName("Candidate")
                .email("admin.candidate@example.com")
                .phone("555555556")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_ADMIN)))
                .regions(new ArrayList<>())
                .build();

        assertThatThrownBy(() -> workerService.create(dto))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
        verify(userService, never()).createCredentials(any(), any());
    }

    @Test
    void create_shouldCreateAdmin_whenAdminGrantsAdminRole() {
        authorize(firstWorker.getId(), Role.ROLE_ADMIN);
        var dto = CreateWorkerDto.builder()
                .firstName("Admin")
                .lastName("Created")
                .email("admin.created@example.com")
                .phone("555555555")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_ADMIN)))
                .regions(new ArrayList<>())
                .build();

        var created = workerService.create(dto);

        assertThat(created.getRoles()).containsExactly(Role.ROLE_ADMIN);
    }

    @Test
    void update_shouldThrowAccessException_whenNonAdminGrantsAdminRole() {
        authorize(firstWorker.getId(), Role.ROLE_SERVICE_MANAGER);
        var dto = UpdateWorkerDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .sex(Sex.FEMALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_ADMIN, Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(thirdRegion.getId()).build())))
                .build();

        assertThatThrownBy(() -> workerService.update(secondWorker.getId(), dto))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
        entityManager.flush();
        entityManager.clear();
        assertThat(workerRepository.findById(secondWorker.getId()).orElseThrow().getRoles())
                .containsExactly(Role.ROLE_SERVICE_COORDINATOR);
    }

    @Test
    void update_shouldThrowAccessException_whenNonAdminUpdatesAdmin() {
        var admin = saveAdmin();
        authorize(firstWorker.getId(), Role.ROLE_SERVICE_MANAGER);
        var dto = UpdateWorkerDto.builder()
                .firstName("Demoted")
                .lastName("Admin")
                .email("demoted.admin@example.com")
                .phone("555555557")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_COORDINATOR)))
                .regions(new ArrayList<>())
                .build();

        assertThatThrownBy(() -> workerService.update(admin.getId(), dto))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
        verify(userService, never()).publishUserUpdate(any(Worker.class));
    }

    @Test
    void delete_shouldThrowAccessException_whenNonAdminDeletesAdmin() {
        var admin = saveAdmin();
        authorize(firstWorker.getId(), Role.ROLE_SERVICE_MANAGER);

        assertThatThrownBy(() -> workerService.delete(admin.getId()))
                .isInstanceOf(AccessException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.ACCESS_DENIED);
        verify(userService, never()).delete(any());
    }

    @Test
    void delete_shouldDeleteAdmin_whenCurrentUserIsAdmin() {
        var admin = saveAdmin();
        authorize(firstWorker.getId(), Role.ROLE_ADMIN);

        workerService.delete(admin.getId());

        verify(userService).delete(argThat(user -> admin.getId().equals(user.getId())));
    }

    @Test
    void update_shouldKeepAuthentication_whenCredentialsAreNotSent() {
        var id = firstWorker.getId();
        var dto = UpdateWorkerDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("111111111")
                .sex(Sex.MALE)
                .roles(new HashSet<>(Set.of(Role.ROLE_SERVICE_MANAGER)))
                .regions(new ArrayList<>(List.of(RegionDto.builder().id(firstRegion.getId()).build())))
                .build();

        var updated = workerService.update(id, dto);

        assertThat(updated.getAuthEnabled()).isTrue();
        verify(userService).updateCredentials(updated, null, true);
        verify(userService).checkEmailCanBeChanged(argThat(user -> id.equals(user.getId())),
                eq("john.doe@example.com"));
    }

    private Worker saveAdmin() {
        var admin = createTestWorker(3, new ArrayList<>());
        admin.setRoles(new HashSet<>(Set.of(Role.ROLE_ADMIN)));
        admin.setCurrentRole(Role.ROLE_ADMIN);
        admin = workerRepository.save(admin);
        entityManager.flush();
        entityManager.clear();
        return admin;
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

    private void markDeleted(Worker worker) {
        var savedWorker = workerRepository.findById(worker.getId()).orElseThrow();
        savedWorker.setDeleted(true);
        workerRepository.save(savedWorker);
        entityManager.flush();
        entityManager.clear();
    }
}
