package ust.servicetool.service.root.domain.user.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.amqp.domain.security.dto.UserAuthUpdateDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.exception.code.UserExceptionCode;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.UserEventProducer;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.service.SecurityService;

import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.root.domain.user.datafactory.UserTestData.createTestUser;

class UserServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;
    @Autowired
    private WorkerRepository workerRepository;
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private UserEventProducer userEventProducer;
    @MockitoBean
    private SecurityProvider securityProvider;
    @MockitoBean
    private UserHistoryService userHistoryService;
    @MockitoBean
    private SecurityService securityService;

    private User firstUser;
    private User secondUser;
    private User thirdUser;

    @BeforeEach
    void setUp() {
        serviceRequestRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();

        firstUser = userRepository.save(createTestUser(
                1,
                EnumSet.of(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER),
                Role.ROLE_ADMIN
        ));

        secondUser = userRepository.save(createTestUser(
                2,
                EnumSet.of(Role.ROLE_SERVICE_COORDINATOR),
                Role.ROLE_SERVICE_COORDINATOR
        ));

        thirdUser = userRepository.save(createTestUser(
                3,
                EnumSet.of(Role.ROLE_COMPANY_CONTACT_PERSON),
                Role.ROLE_COMPANY_CONTACT_PERSON
        ));
    }

    @AfterEach
    void tearDown() {
        serviceRequestRepository.deleteAll();
        contactPersonRepository.deleteAll();
        workerRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void findById_shouldReturnUser_whenUserExists() {
        var result = userService.findById(firstUser.getId());

        assertThat(result)
                .isPresent()
                .get()
                .extracting(User::getId)
                .isEqualTo(firstUser.getId());
    }

    @Test
    void findById_shouldReturnEmpty_whenUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );

        assertThat(userService.findById(nonExistingId)).isEmpty();
    }

    @Test
    void getByIdOrThrow_shouldReturnUser_whenUserExists() {
        var result = userService.getByIdOrThrow(firstUser.getId());

        assertThat(result.getId()).isEqualTo(firstUser.getId());
    }

    @Test
    void getByIdOrThrow_shouldThrowException_whenUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );

        assertThatThrownBy(() -> userService.getByIdOrThrow(nonExistingId))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void getByIdAndRoleOrThrow_shouldReturnUser_whenUserWithRoleExists() {
        var id = firstUser.getId();
        var role = Role.ROLE_ADMIN;

        var result = userService.getByIdAndRoleOrThrow(id, role);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getRoles()).contains(role);
    }

    @Test
    void getByIdAndRoleOrThrow_shouldThrowException_whenUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );

        assertThatThrownBy(() -> userService.getByIdAndRoleOrThrow(nonExistingId, Role.ROLE_ADMIN))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getByIdAndRoleOrThrow_shouldThrowException_whenUserDoesNotHaveRole() {
        var id = secondUser.getId();

        assertThatThrownBy(() -> userService.getByIdAndRoleOrThrow(id, Role.ROLE_ADMIN))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void findAllByIds_shouldReturnAllFoundUsers() {
        var ids = List.of(firstUser.getId(), secondUser.getId());

        var result = userService.findAllByIds(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(User::getId)
                .containsExactlyInAnyOrder(firstUser.getId(), secondUser.getId());
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenNoUsersExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId(),
                firstNonExistingId
        );

        var result = userService.findAllByIds(List.of(firstNonExistingId, secondNonExistingId));

        assertThat(result).isEmpty();
    }

    @Test
    void findAllByIds_shouldReturnEmptyList_whenIdsAreEmpty() {
        assertThat(userService.findAllByIds(List.of())).isEmpty();
    }

    @Test
    void getAllByIdOrThrow_shouldReturnAllUsers_whenAllUsersExist() {
        var ids = List.of(firstUser.getId(), secondUser.getId());

        var result = userService.getAllByIdOrThrow(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(User::getId)
                .containsExactlyInAnyOrder(firstUser.getId(), secondUser.getId());
    }

    @Test
    void getAllByIdOrThrow_shouldReturnEmptyList_whenIdsAreEmpty() {
        assertThat(userService.getAllByIdOrThrow(List.of())).isEmpty();
    }

    @Test
    void getAllByIdOrThrow_shouldThrowException_whenAnyUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );
        var ids = List.of(firstUser.getId(), nonExistingId);

        assertThatThrownBy(() -> userService.getAllByIdOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_DOES_NOT_EXIST);
    }

    @Test
    void getAllByIdOrThrow_shouldThrowException_whenMultipleUsersDoNotExist() {
        var firstNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );
        var secondNonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId(),
                firstNonExistingId
        );
        var ids = List.of(firstUser.getId(), firstNonExistingId, secondNonExistingId);

        assertThatThrownBy(() -> userService.getAllByIdOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_DOES_NOT_EXIST);
    }

    @Test
    @Transactional
    void updateCurrentRole_shouldUpdateCurrentRole_whenUserHasRole() {
        var id = firstUser.getId();
        var newRole = Role.ROLE_SERVICE_MANAGER;

        var updated = userService.updateCurrentRole(id, newRole);

        assertThat(updated.getCurrentRole()).isEqualTo(newRole);
        assertThat(userRepository.findById(id))
                .isPresent()
                .get()
                .extracting(User::getCurrentRole)
                .isEqualTo(newRole);
    }

    @Test
    @Transactional
    void updateCurrentRole_shouldThrowValidationException_whenUserDoesNotHaveRole() {
        var id = secondUser.getId();
        var currentRole = secondUser.getCurrentRole();

        assertThatThrownBy(() -> userService.updateCurrentRole(id, Role.ROLE_ADMIN))
                .isInstanceOf(ValidationException.class);

        assertThat(userRepository.findById(id))
                .isPresent()
                .get()
                .extracting(User::getCurrentRole)
                .isEqualTo(currentRole);
    }

    @Test
    void updateSettings_shouldUpdateUserSettings() {
        var id = firstUser.getId();
        var dto = UserSettingsDto.builder()
                .firstName("UpdatedFirstName")
                .lastName("UpdatedLastName")
                .middleName("UpdatedMiddleName")
                .email("updated@example.com")
                .phone("777123456")
                .build();

        var updated = userService.updateSettings(id, dto);

        assertThat(updated.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(updated.getLastName()).isEqualTo(dto.getLastName());
        assertThat(updated.getMiddleName()).isEqualTo(dto.getMiddleName());
        assertThat(updated.getEmail()).isEqualTo(dto.getEmail());
        assertThat(updated.getPhone()).isEqualTo(dto.getPhone());

        assertThat(userRepository.findById(id))
                .isPresent()
                .get()
                .satisfies(user -> {
                    assertThat(user.getFirstName()).isEqualTo(dto.getFirstName());
                    assertThat(user.getLastName()).isEqualTo(dto.getLastName());
                    assertThat(user.getMiddleName()).isEqualTo(dto.getMiddleName());
                    assertThat(user.getEmail()).isEqualTo(dto.getEmail());
                    assertThat(user.getPhone()).isEqualTo(dto.getPhone());
                });
        verify(userHistoryService).toHistoryDto(argThat(user -> id.equals(user.getId())));
        verify(userHistoryService).createHistoryForUpdatedUserSettings(any(), eq(updated));
    }

    @Test
    void updateSettings_shouldCheckEmailInSecurity_whenEmailChanges() {
        var id = firstUser.getId();
        var dto = settingsDtoWithEmail("changed@example.com");

        userService.updateSettings(id, dto);

        verify(securityService).checkEmailAvailability(id, "changed@example.com");
    }

    @Test
    void updateSettings_shouldNotCheckEmail_whenEmailDoesNotChange() {
        var id = firstUser.getId();
        var dto = settingsDtoWithEmail(firstUser.getEmail());

        userService.updateSettings(id, dto);

        verify(securityService, never()).checkEmailAvailability(any(), any());
    }

    @Test
    void updateSettings_shouldNotChangeUser_whenEmailIsTaken() {
        var id = firstUser.getId();
        var oldEmail = firstUser.getEmail();
        var dto = settingsDtoWithEmail("taken@example.com");
        doThrow(new IllegalStateException("Email already exists"))
                .when(securityService).checkEmailAvailability(id, "taken@example.com");

        assertThatThrownBy(() -> userService.updateSettings(id, dto))
                .isInstanceOf(IllegalStateException.class);

        assertThat(userRepository.findById(id).orElseThrow().getEmail()).isEqualTo(oldEmail);
        verify(userEventProducer, never()).publishUserUpdateEvent(any());
    }

    private UserSettingsDto settingsDtoWithEmail(String email) {
        return UserSettingsDto.builder()
                .firstName("SettingsFirstName")
                .lastName("SettingsLastName")
                .email(email)
                .phone("777123456")
                .build();
    }

    @Test
    void updateSettings_shouldThrowException_whenUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );
        var dto = UserSettingsDto.builder()
                .firstName("UpdatedFirstName")
                .lastName("UpdatedLastName")
                .email("updated@example.com")
                .build();

        assertThatThrownBy(() -> userService.updateSettings(nonExistingId, dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateUserAuthInfo_shouldUpdateAuthEnabled_whenUserExists() {
        var dto = UserAuthUpdateDto.builder()
                .userId(firstUser.getId())
                .authEnabled(false)
                .build();

        var updatedUser = userService.updateUserAuthInfo(dto);

        assertThat(updatedUser.getAuthEnabled()).isFalse();

        var savedUser = userRepository.findById(firstUser.getId()).orElseThrow();
        assertThat(savedUser.getAuthEnabled()).isFalse();
        verify(userHistoryService).toHistoryDto(argThat(user -> firstUser.getId().equals(user.getId())));
        verify(userHistoryService).createHistoryForUpdatedUser(any(), eq(updatedUser));
    }

    @Test
    void updateUserAuthInfo_shouldThrowEntityNotFoundException_whenUserDoesNotExist() {
        var userId = Long.MAX_VALUE;
        var dto = UserAuthUpdateDto.builder()
                .userId(userId)
                .authEnabled(false)
                .build();

        assertThatThrownBy(() -> userService.updateUserAuthInfo(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_shouldMarkUserAsDeletedAndDisableAuthAndPublishEvent() {
        when(securityProvider.fetchUserId()).thenReturn(firstUser.getId());
        var user = userService.getByIdOrThrow(secondUser.getId());

        userService.delete(user);
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findById(secondUser.getId()))
                .isPresent()
                .get()
                .satisfies(deletedUser -> {
                    assertThat(deletedUser.getDeleted()).isTrue();
                    assertThat(deletedUser.getAuthEnabled()).isFalse();
                });
        var captor = ArgumentCaptor.forClass(UserUpdateDto.class);
        verify(userEventProducer).publishUserUpdateEvent(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(secondUser.getId());
        assertThat(captor.getValue().getDeleted()).isTrue();
    }

    @Test
    void delete_shouldThrowStateConflictException_whenUserIsAlreadyDeleted() {
        when(securityProvider.fetchUserId()).thenReturn(firstUser.getId());
        markDeleted(secondUser);
        var user = userService.getByIdOrThrow(secondUser.getId());

        assertThatThrownBy(() -> userService.delete(user))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);
        verify(userEventProducer, never()).publishUserUpdateEvent(any());
    }

    @Test
    void delete_shouldThrowValidationException_whenUserDeletesThemselves() {
        when(securityProvider.fetchUserId()).thenReturn(firstUser.getId());
        var user = userService.getByIdOrThrow(firstUser.getId());

        assertThatThrownBy(() -> userService.delete(user))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_CANNOT_DELETE_THEMSELVES);
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findById(firstUser.getId()))
                .isPresent()
                .get()
                .extracting(User::getDeleted)
                .isEqualTo(false);
        verify(userEventProducer, never()).publishUserUpdateEvent(any());
    }

    @Test
    void checkIsNotDeleted_shouldPass_whenUserIsNotDeleted() {
        var user = userService.getByIdOrThrow(firstUser.getId());

        userService.checkIsNotDeleted(user);

        assertThat(user.getDeleted()).isFalse();
    }

    @Test
    void checkIsNotDeleted_shouldThrowStateConflictException_whenUserIsDeleted() {
        markDeleted(firstUser);
        var user = userService.getByIdOrThrow(firstUser.getId());

        assertThatThrownBy(() -> userService.checkIsNotDeleted(user))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);
    }

    @Test
    void updateCurrentRole_shouldThrowStateConflictException_whenUserIsDeleted() {
        markDeleted(firstUser);

        assertThatThrownBy(() -> userService.updateCurrentRole(firstUser.getId(), Role.ROLE_SERVICE_MANAGER))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);
    }

    @Test
    void updateSettings_shouldThrowStateConflictException_whenUserIsDeleted() {
        markDeleted(firstUser);
        var dto = UserSettingsDto.builder()
                .firstName("UpdatedFirstName")
                .lastName("UpdatedLastName")
                .email("updated@example.com")
                .phone("777123456")
                .build();

        assertThatThrownBy(() -> userService.updateSettings(firstUser.getId(), dto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", UserExceptionCode.USER_IS_DELETED);
        verify(userEventProducer, never()).publishUserUpdateEvent(any());
        verify(userHistoryService, never()).createHistoryForUpdatedUserSettings(any(), any());
    }

    private void markDeleted(User user) {
        var savedUser = userRepository.findById(user.getId()).orElseThrow();
        savedUser.setDeleted(true);
        userRepository.save(savedUser);
        entityManager.flush();
        entityManager.clear();
    }
}
