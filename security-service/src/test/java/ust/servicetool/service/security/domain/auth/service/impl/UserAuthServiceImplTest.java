package ust.servicetool.service.security.domain.auth.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import ust.servicetool.common.security.domain.UserRegistrationType;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.amqp.domain.root.dto.UserUpdateDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.service.security.domain.auth.UserAuth;
import ust.servicetool.service.security.domain.auth.mapper.UserAuthMapper;
import ust.servicetool.service.security.domain.auth.repository.UserAuthRepository;
import ust.servicetool.service.security.domain.auth.service.UserAuthEventProducer;
import ust.servicetool.service.security.domain.auth.strategy.registration.UserRegistrationStrategy;
import ust.servicetool.service.security.domain.exception.ErrorParamMapper;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;
import ust.servicetool.service.security.domain.jwt.service.RefreshSessionService;
import ust.servicetool.service.security.domain.registration.service.UserRegistrationService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAuthServiceImplTest {

    @Mock
    private UserAuthRepository userAuthRepository;

    @Mock
    private UserAuthMapper userAuthMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ErrorParamMapper errorParamMapper;

    @Mock
    private UserAuthEventProducer userAuthEventProducer;

    @Mock
    private RefreshSessionService refreshSessionService;

    @Mock
    private UserRegistrationService userRegistrationService;

    @Mock
    private UserRegistrationStrategy userRegistrationStrategy;

    @Mock
    private UserRegistrationStrategy authorityRegistrationStrategy;

    private UserAuthServiceImpl userAuthService;

    @BeforeEach
    void setUp() {
        userAuthService = new UserAuthServiceImpl(
                userAuthRepository,
                userAuthMapper,
                passwordEncoder,
                errorParamMapper,
                userAuthEventProducer,
                refreshSessionService,
                userRegistrationService,
                List.of(authorityRegistrationStrategy, userRegistrationStrategy)
        );
    }

    @Test
    void findByUserId_shouldReturnUserAuth_whenUserAuthExists() {
        var userId = 1L;
        var userAuth = UserAuth.builder()
                .userId(userId)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.findByUserId(userId);

        assertThat(result).contains(userAuth);
        verify(userAuthRepository).findByUserId(userId);
    }

    @Test
    void findByUserIdAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var userId = 1L;
        var userAuth = UserAuth.builder()
                .userId(userId)
                .authEnabled(true)
                .build();
        when(userAuthRepository.findByUserIdAndAuthEnabledTrue(userId)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.findByUserIdAndAuthEnabled(userId);

        assertThat(result).contains(userAuth);
        verify(userAuthRepository).findByUserIdAndAuthEnabledTrue(userId);
    }

    @Test
    void findByLoginAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var login = "test";
        var userAuth = UserAuth.builder()
                .login(login)
                .authEnabled(true)
                .build();
        when(userAuthRepository.findByLoginAndAuthEnabledTrue(login)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.findByLoginAndAuthEnabled(login);

        assertThat(result).contains(userAuth);
        verify(userAuthRepository).findByLoginAndAuthEnabledTrue(login);
    }

    @Test
    void findByEmailAndAuthEnabled_shouldReturnUserAuth_whenAuthIsEnabled() {
        var email = "test@example.com";
        var userAuth = UserAuth.builder()
                .email(email)
                .authEnabled(true)
                .build();
        when(userAuthRepository.findByEmailAndAuthEnabledTrue(email)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.findByEmailAndAuthEnabled(email);

        assertThat(result).contains(userAuth);
        verify(userAuthRepository).findByEmailAndAuthEnabledTrue(email);
    }

    @Test
    void getByUserIdOrThrow_shouldReturnUserAuth_whenUserAuthExists() {
        var userId = 1L;
        var userAuth = UserAuth.builder()
                .userId(userId)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.getByUserIdOrThrow(userId);

        assertThat(result).isEqualTo(userAuth);
    }

    @Test
    void getByUserIdOrThrow_shouldThrowEntityNotFoundException_whenUserAuthDoesNotExist() {
        var userId = 1L;
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userAuthService.getByUserIdOrThrow(userId))
                .isInstanceOf(EntityNotFoundException.class);

        verify(errorParamMapper).mapToParamDto(userId);
    }

    @Test
    void getByEmailAndAuthEnabledOrThrow_shouldReturnUserAuth_whenUserAuthExists() {
        var email = "test@example.com";
        var userAuth = UserAuth.builder()
                .email(email)
                .authEnabled(true)
                .build();
        when(userAuthRepository.findByEmailAndAuthEnabledTrue(email)).thenReturn(Optional.of(userAuth));

        var result = userAuthService.getByEmailAndAuthEnabledOrThrow(email);

        assertThat(result).isEqualTo(userAuth);
    }

    @Test
    void getByEmailAndAuthEnabledOrThrow_shouldThrowEntityNotFoundException_whenUserAuthDoesNotExist() {
        var email = "test@example.com";
        when(userAuthRepository.findByEmailAndAuthEnabledTrue(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userAuthService.getByEmailAndAuthEnabledOrThrow(email))
                .isInstanceOf(EntityNotFoundException.class);

        verify(errorParamMapper).mapToParamDto(email);
    }

    @Test
    void create_shouldReturnUserAuth_whenRegistrationStrategyExists() {
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .build();
        var userAuth = UserAuth.builder()
                .userId(1L)
                .build();
        when(authorityRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.AUTHORITY_REGISTRATION);
        when(userRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.USER_REGISTRATION);
        when(authorityRegistrationStrategy.createAndSaveUserAuth(userCredentialsDto)).thenReturn(userAuth);

        ReflectionTestUtils.invokeMethod(userAuthService, "init");

        var result = userAuthService.create(userCredentialsDto);

        assertThat(result).isEqualTo(userAuth);
        verify(authorityRegistrationStrategy).createAndSaveUserAuth(userCredentialsDto);
        verify(userRegistrationStrategy, never()).createAndSaveUserAuth(userCredentialsDto);
    }

    @Test
    void create_shouldReturnNull_whenRegistrationStrategyDoesNotExist() {
        var userCredentialsDto = UserCredentialsDto.builder()
                .registrationType(null)
                .build();
        when(authorityRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.AUTHORITY_REGISTRATION);
        when(userRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.USER_REGISTRATION);

        ReflectionTestUtils.invokeMethod(userAuthService, "init");

        var result = userAuthService.create(userCredentialsDto);

        assertThat(result).isNull();
        verify(authorityRegistrationStrategy, never()).createAndSaveUserAuth(userCredentialsDto);
        verify(userRegistrationStrategy, never()).createAndSaveUserAuth(userCredentialsDto);
    }

    @Test
    void update_shouldUpdateUserAuth_whenUserAuthExists() {
        var userId = 1L;
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .authEnabled(true)
                .build();
        var userAuth = UserAuth.builder()
                .userId(userId)
                .authEnabled(false)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result).isEqualTo(userAuth);
        verify(userAuthMapper).updateUserCredentials(userAuth, userCredentialsDto);
        verify(userAuthRepository).save(userAuth);
        verify(refreshSessionService, never()).revokeAllByUserId(userId, RefreshSessionRevokeReason.USER_AUTH_DISABLED);
    }

    @Test
    void update_shouldRevokeSessions_whenAuthIsDisabled() {
        var userId = 1L;
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .authEnabled(false)
                .build();
        var userAuth = UserAuth.builder()
                .userId(userId)
                .authEnabled(true)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result).isEqualTo(userAuth);
        verify(userAuthMapper).updateUserCredentials(userAuth, userCredentialsDto);
        verify(userAuthRepository).save(userAuth);
        verify(refreshSessionService).revokeAllByUserId(userId, RefreshSessionRevokeReason.USER_AUTH_DISABLED);
    }

    @Test
    void update_shouldCreateUserAuth_whenUserAuthDoesNotExist() {
        var userId = 1L;
        var userCredentialsDto = UserCredentialsDto.builder()
                .userId(userId)
                .registrationType(UserRegistrationType.AUTHORITY_REGISTRATION)
                .build();
        var userAuth = UserAuth.builder()
                .userId(userId)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(authorityRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.AUTHORITY_REGISTRATION);
        when(userRegistrationStrategy.getRegistrationType())
                .thenReturn(UserRegistrationType.USER_REGISTRATION);
        when(authorityRegistrationStrategy.createAndSaveUserAuth(userCredentialsDto)).thenReturn(userAuth);

        ReflectionTestUtils.invokeMethod(userAuthService, "init");

        var result = userAuthService.update(userCredentialsDto);

        assertThat(result).isEqualTo(userAuth);
        verify(authorityRegistrationStrategy).createAndSaveUserAuth(userCredentialsDto);
        verify(userAuthRepository, never()).save(any(UserAuth.class));
    }

    @Test
    void updateUserInfo_shouldDisableAuthAndRevokeSessions_whenUserIsDeleted() {
        var userId = 1L;
        var userAuth = UserAuth.builder()
                .userId(userId)
                .password("encoded-password")
                .authEnabled(true)
                .build();
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .deleted(true)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.updateUserInfo(userUpdateDto);

        assertThat(result).isEqualTo(userAuth);
        assertThat(result.getAuthEnabled()).isFalse();
        assertThat(result.getPassword()).isNull();
        verify(userAuthMapper).updateUserInfo(userAuth, userUpdateDto);
        verify(userAuthRepository).save(userAuth);
        verify(refreshSessionService).revokeAllByUserId(userId, RefreshSessionRevokeReason.USER_DELETED);
    }

    @Test
    void updateUserInfo_shouldNotRevokeSessions_whenUserIsNotDeleted() {
        var userId = 1L;
        var userAuth = UserAuth.builder()
                .userId(userId)
                .password("encoded-password")
                .authEnabled(true)
                .build();
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .deleted(false)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.of(userAuth));
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.updateUserInfo(userUpdateDto);

        assertThat(result).isEqualTo(userAuth);
        assertThat(result.getAuthEnabled()).isTrue();
        assertThat(result.getPassword()).isEqualTo("encoded-password");
        verify(userAuthRepository).save(userAuth);
        verify(refreshSessionService, never()).revokeAllByUserId(userId, RefreshSessionRevokeReason.USER_DELETED);
    }

    @Test
    void updateUserInfo_shouldThrowEntityNotFoundException_whenUserAuthDoesNotExist() {
        var userId = 1L;
        var userUpdateDto = UserUpdateDto.builder()
                .id(userId)
                .build();
        when(userAuthRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userAuthService.updateUserInfo(userUpdateDto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(userAuthRepository, never()).save(any(UserAuth.class));
        verify(refreshSessionService, never()).revokeAllByUserId(
                userId, RefreshSessionRevokeReason.USER_DELETED);
    }

    @Test
    void enableAuth_shouldEncodePasswordAndPublishUpdate_whenCalled() {
        var userId = 1L;
        var rawPassword = "password";
        var encodedPassword = "encoded-password";
        var userAuth = UserAuth.builder()
                .userId(userId)
                .authEnabled(false)
                .build();
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.enableAuth(userAuth, rawPassword);

        assertThat(result).isEqualTo(userAuth);
        verify(passwordEncoder).encode(rawPassword);
        verify(userAuthMapper).updatePasswordAndAuthEnabled(userAuth, encodedPassword, true);
        verify(userAuthRepository).save(userAuth);
        verify(userAuthMapper).toUserAuthUpdateDto(userAuth);
        verify(userAuthEventProducer).publishUserAuthUpdateEvent(null);
    }

    @Test
    void upgradeUserPasswordEncoding_shouldThrowIllegalArgumentException_whenPasswordDoesNotMatch() {
        var userAuth = UserAuth.builder()
                .password("encoded-password")
                .build();
        var rawPassword = "wrong-password";
        when(passwordEncoder.matches(rawPassword, "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rawPassword must match encodedPassword in userAuth");

        verify(passwordEncoder, never()).upgradeEncoding("encoded-password");
        verify(userAuthRepository, never()).save(userAuth);
    }

    @Test
    void upgradeUserPasswordEncoding_shouldReturnUserAuth_whenEncodingDoesNotNeedUpgrade() {
        var userAuth = UserAuth.builder()
                .password("encoded-password")
                .build();
        var rawPassword = "password";
        when(passwordEncoder.matches(rawPassword, "encoded-password")).thenReturn(true);
        when(passwordEncoder.upgradeEncoding("encoded-password")).thenReturn(false);

        var result = userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword);

        assertThat(result).isSameAs(userAuth);
        verify(userAuthRepository, never()).save(userAuth);
    }

    @Test
    void upgradeUserPasswordEncoding_shouldSaveUserAuth_whenEncodingNeedsUpgrade() {
        var userAuth = UserAuth.builder()
                .password("encoded-password")
                .build();
        var rawPassword = "password";
        var newEncodedPassword = "new-encoded-password";
        when(passwordEncoder.matches(rawPassword, "encoded-password")).thenReturn(true);
        when(passwordEncoder.upgradeEncoding("encoded-password")).thenReturn(true);
        when(passwordEncoder.encode(rawPassword)).thenReturn(newEncodedPassword);
        when(userAuthRepository.save(userAuth)).thenReturn(userAuth);

        var result = userAuthService.upgradeUserPasswordEncoding(userAuth, rawPassword);

        assertThat(result).isSameAs(userAuth);
        assertThat(result.getPassword()).isEqualTo(newEncodedPassword);
        verify(userAuthRepository).save(userAuth);
    }
}
