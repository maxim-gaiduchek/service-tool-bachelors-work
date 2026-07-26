package ust.servicetool.service.root.domain.user.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.testutils.GenerationUtils;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import ust.servicetool.service.root.domain.request.repository.ServiceRequestRepository;
import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.service.root.domain.user.dto.UserSettingsDto;
import ust.servicetool.service.root.domain.user.repository.ContactPersonRepository;
import ust.servicetool.service.root.domain.user.repository.UserRepository;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;

import static ust.servicetool.service.root.domain.user.datafactory.UserTestData.createTestUser;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceImplTest extends AbstractIntegrationTest {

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

    private User firstUser;
    private User secondUser;
    private User thirdUser;

    @BeforeEach
    void setUp() {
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
    void getByIdAndRoleOrThrow_shouldThrowException_whenUserWithRoleDoesNotExist() {
        var id = secondUser.getId();
        var role = Role.ROLE_ADMIN;

        assertThatThrownBy(() -> userService.getByIdAndRoleOrThrow(id, role))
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
        var ids = List.of(firstNonExistingId, secondNonExistingId);

        var result = userService.findAllByIds(ids);

        assertThat(result).isEmpty();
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
    void getAllByIdOrThrow_shouldThrowException_whenAnyUserDoesNotExist() {
        var nonExistingId = GenerationUtils.generateRandomPositiveLongNotIn(
                firstUser.getId(),
                secondUser.getId(),
                thirdUser.getId()
        );
        var ids = List.of(firstUser.getId(), nonExistingId);

        assertThatThrownBy(() -> userService.getAllByIdOrThrow(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @Transactional
    void updateCurrentRole_shouldUpdateCurrentRole_whenUserHasRole() {
        var id = firstUser.getId();
        var newRole = Role.ROLE_SERVICE_MANAGER;

        var updated = userService.updateCurrentRole(id, newRole);

        assertThat(updated.getCurrentRole()).isEqualTo(newRole);

        var persisted = userRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .extracting(User::getCurrentRole)
                .isEqualTo(newRole);
    }

    @Test
    @Transactional
    void updateCurrentRole_shouldThrowValidationException_whenUserDoesNotHaveRole() {
        var id = secondUser.getId();
        var newRole = Role.ROLE_ADMIN;

        assertThatThrownBy(() -> userService.updateCurrentRole(id, newRole))
                .isInstanceOf(ValidationException.class);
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

        var persisted = userRepository.findById(id);
        assertThat(persisted)
                .isPresent()
                .get()
                .satisfies(user -> {
                    assertThat(user.getFirstName()).isEqualTo(dto.getFirstName());
                    assertThat(user.getLastName()).isEqualTo(dto.getLastName());
                    assertThat(user.getMiddleName()).isEqualTo(dto.getMiddleName());
                    assertThat(user.getEmail()).isEqualTo(dto.getEmail());
                    assertThat(user.getPhone()).isEqualTo(dto.getPhone());
                });
    }
}
