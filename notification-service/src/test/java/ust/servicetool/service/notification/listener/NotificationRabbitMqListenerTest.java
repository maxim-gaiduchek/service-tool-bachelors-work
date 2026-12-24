package ust.servicetool.service.notification.listener;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.notification.exception.code.EmailExceptionCode;
import ust.servicetool.service.notification.service.NotificationService;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationRabbitMqListenerTest {

    private static final String RECIPIENT = "recipient@example.com";

    @Mock
    private NotificationService notificationService;

    private ValidatorFactory validatorFactory;
    private NotificationRabbitMqListener listener;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        listener = new NotificationRabbitMqListener(notificationService, validatorFactory.getValidator());
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    @Test
    void handleSendPasswordRecovery_shouldSendEmail_whenRequestIsValid() {
        var requestDto = SendPasswordRecoveryEmailRequestDto.builder()
                .to(RECIPIENT)
                .token("token")
                .validityDays(1L)
                .build();

        listener.handleSendPasswordRecovery(requestDto);

        verify(notificationService).sendPasswordRecovery(requestDto);
    }

    @Test
    void handleSendPasswordRecovery_shouldThrowValidationException_whenRecipientIsInvalid() {
        var requestDto = SendPasswordRecoveryEmailRequestDto.builder()
                .to("not-an-email")
                .token("token")
                .validityDays(1L)
                .build();

        assertThatThrownBy(() -> listener.handleSendPasswordRecovery(requestDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", EmailExceptionCode.EMAIL_REQUEST_IS_INVALID);
        verifyNoInteractions(notificationService);
    }

    @Test
    void handleNewServiceRequest_shouldThrowValidationException_whenRequiredFieldsAreMissing() {
        var requestDto = SendNewServiceRequestEmailRequestDto.builder()
                .to(RECIPIENT)
                .build();

        assertThatThrownBy(() -> listener.handleNewServiceRequest(requestDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", EmailExceptionCode.EMAIL_REQUEST_IS_INVALID);
        verifyNoInteractions(notificationService);
    }
}
