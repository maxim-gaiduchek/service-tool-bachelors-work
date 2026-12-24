package ust.servicetool.service.notification.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendPasswordRecoveryEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendRegistrationLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.ServiceRequestUnitEmailDto;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.notification.config.ThymeleafConfiguration;
import ust.servicetool.service.notification.domain.EmailContent;
import ust.servicetool.service.notification.service.EmailSender;
import ust.servicetool.service.notification.service.TemplateService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    private static final String DOMAIN = "https://service-tool.example.com";
    private static final String RECIPIENT = "recipient@example.com";
    private static final String LOGIN = "test-login";
    private static final String PASSWORD = "Test-Password-123";
    private static final String TOKEN = "test-token";
    private static final long SERVICE_REQUEST_ID = 42L;
    private static final String COMPANY_NAME = "Test Company";
    private static final String UNPROCESSED_ATTRIBUTE_PATTERN = "\\sth:\\w+=";

    @Mock
    private EmailSender emailSender;

    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(emailSender, new TemplateService(buildTemplateEngine()));
        ReflectionTestUtils.setField(notificationService, "domain", DOMAIN);
    }

    @Test
    void sendCredentials_shouldSendCredentialsAndLoginLink() {
        var requestDto = SendCredentialsEmailRequestDto.builder()
                .to(RECIPIENT)
                .login(LOGIN)
                .password(PASSWORD)
                .build();

        notificationService.sendCredentials(requestDto);

        var content = captureSentContent();

        assertThat(content.subject()).isEqualTo("Створено новий акаунт / New account created");
        assertThat(content.html()).contains(LOGIN, PASSWORD, "href=\"" + DOMAIN + "/login\"", "cid:logo");
        assertThat(content.text()).contains("Логін: " + LOGIN, "Password: " + PASSWORD, DOMAIN + "/login");
        assertRendered(content);
    }

    @Test
    void sendRegistrationLink_shouldSendActivationLinkWithValidity() {
        var requestDto = SendRegistrationLinkEmailRequestDto.builder()
                .to(RECIPIENT)
                .token(TOKEN)
                .validityDays(1L)
                .build();

        notificationService.sendRegistrationLink(requestDto);

        var content = captureSentContent();
        var activationUrl = DOMAIN + "/registration?t=" + TOKEN;

        assertThat(content.subject()).isEqualTo("Створено новий акаунт / New account created");
        assertThat(content.html()).contains("href=\"" + activationUrl + "\"", ">" + activationUrl + "<",
                "протягом 1 доби", "valid for 1 day.");
        assertThat(content.text()).contains(activationUrl, "протягом 1 доби", "valid for 1 day.");
        assertRendered(content);
    }

    @Test
    void sendPasswordRecovery_shouldSendRecoveryLinkWithPluralValidity() {
        var requestDto = SendPasswordRecoveryEmailRequestDto.builder()
                .to(RECIPIENT)
                .token(TOKEN)
                .validityDays(3L)
                .build();

        notificationService.sendPasswordRecovery(requestDto);

        var content = captureSentContent();
        var recoveryUrl = DOMAIN + "/password-recovery/reset?t=" + TOKEN;

        assertThat(content.subject()).isEqualTo("Відновлення пароля / Password recovery");
        assertThat(content.html()).contains("href=\"" + recoveryUrl + "\"", "протягом 3 діб", "valid for 3 days.");
        assertThat(content.text()).contains(recoveryUrl, "протягом 3 діб", "valid for 3 days.");
        assertRendered(content);
    }

    @Test
    void sendNewServiceRequest_shouldSendRequestDetailsAndLink() {
        var requestDto = buildNewServiceRequestEmailRequestDto(false);

        notificationService.sendNewServiceRequest(requestDto);

        var content = captureSentContent();
        var serviceRequestUrl = DOMAIN + "/service/requests/" + SERVICE_REQUEST_ID;

        assertThat(content.subject())
                .isEqualTo("Нова сервісна заявка №42 / New service request #42");
        assertThat(content.html())
                .contains("href=\"" + serviceRequestUrl + "\"", "Нова сервісна заявка №42", "Ремонт", "Repair",
                        "«" + COMPANY_NAME + "»", "01.11.2026, 09:30", "Техніка", "SN-001 · Model X · Main warehouse",
                        "Обладнання", "SN-002")
                .doesNotContain("Термінова заявка");
        assertThat(content.text()).contains(serviceRequestUrl, "Truck: SN-001 · Model X · Main warehouse",
                "Attachment: SN-002");
        assertRendered(content);
    }

    @Test
    void sendNewServiceRequest_shouldUseEmergencySubjectAndNotice_whenRequestIsEmergency() {
        var requestDto = buildNewServiceRequestEmailRequestDto(true);

        notificationService.sendNewServiceRequest(requestDto);

        var content = captureSentContent();

        assertThat(content.subject())
                .isEqualTo("Термінова сервісна заявка №42 / Emergency service request #42");
        assertThat(content.html()).contains("Термінова заявка", "Emergency request");
        assertThat(content.text()).contains("ТЕРМІНОВА ЗАЯВКА", "EMERGENCY REQUEST");
        assertRendered(content);
    }

    @Test
    void sendNewServiceRequest_shouldFallBackToAvailableTranslation_whenTypeNameIsMissing() {
        var requestDto = buildNewServiceRequestEmailRequestDto(false);
        requestDto.setRequestTypeNames(Map.of(LanguageCode.CZ, "Oprava"));
        requestDto.setCompanyName(null);
        requestDto.setPreferredExecutionDate(null);

        notificationService.sendNewServiceRequest(requestDto);

        var content = captureSentContent();

        assertThat(content.html())
                .contains("Oprava", "У системі створено нову сервісну заявку.")
                .doesNotContain("Бажана дата виконання");
        assertRendered(content);
    }

    private SendNewServiceRequestEmailRequestDto buildNewServiceRequestEmailRequestDto(boolean emergency) {
        return SendNewServiceRequestEmailRequestDto.builder()
                .to(RECIPIENT)
                .serviceRequestId(SERVICE_REQUEST_ID)
                .emergency(emergency)
                .requestTypeNames(Map.of(LanguageCode.UA, "Ремонт", LanguageCode.EN, "Repair"))
                .companyName(COMPANY_NAME)
                .preferredExecutionDate(LocalDate.of(2026, 11, 1))
                .preferredExecutionTime(LocalTime.of(9, 30))
                .units(List.of(
                        ServiceRequestUnitEmailDto.builder()
                                .unitType("TRUCK")
                                .serialNumber("SN-001")
                                .model("Model X")
                                .locationName("Main warehouse")
                                .build(),
                        ServiceRequestUnitEmailDto.builder()
                                .unitType("ATTACHMENT")
                                .serialNumber("SN-002")
                                .build()))
                .build();
    }

    private EmailContent captureSentContent() {
        var captor = ArgumentCaptor.forClass(EmailContent.class);
        verify(emailSender).sendEmail(eq(RECIPIENT), captor.capture());
        return captor.getValue();
    }

    private static void assertRendered(EmailContent content) {
        assertThat(content.html()).doesNotContainPattern(UNPROCESSED_ATTRIBUTE_PATTERN).doesNotContain("${", "[(");
        assertThat(content.text()).doesNotContainPattern(UNPROCESSED_ATTRIBUTE_PATTERN)
                .doesNotContain("${", "[(", "[#", "[/]");
    }

    private static SpringTemplateEngine buildTemplateEngine() {
        var htmlTemplateResolver = new ClassLoaderTemplateResolver();
        htmlTemplateResolver.setPrefix("templates/");
        htmlTemplateResolver.setSuffix(".html");
        htmlTemplateResolver.setTemplateMode(TemplateMode.HTML);
        htmlTemplateResolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        htmlTemplateResolver.setCheckExistence(true);
        htmlTemplateResolver.setOrder(1);
        var templateEngine = new SpringTemplateEngine();
        templateEngine.addTemplateResolver(ThymeleafConfiguration.buildTextTemplateResolver());
        templateEngine.addTemplateResolver(htmlTemplateResolver);
        return templateEngine;
    }
}
