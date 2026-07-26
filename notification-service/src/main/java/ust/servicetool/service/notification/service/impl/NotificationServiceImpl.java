package ust.servicetool.service.notification.service.impl;

import ust.servicetool.common.services.amqp.domain.notification.dto.SendAuthLinkEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendCredentialsEmailRequestDto;
import ust.servicetool.common.services.amqp.domain.notification.dto.SendNewServiceRequestEmailRequestDto;
import ust.servicetool.service.notification.domain.EmailTemplate;
import ust.servicetool.service.notification.service.EmailSender;
import ust.servicetool.service.notification.service.NotificationService;
import ust.servicetool.service.notification.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailSender emailSender;
    private final TemplateService templateService;

    @Override
    public void sendCredentials(SendCredentialsEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_CREDENTIALS)
                .var("login", requestDto.getLogin())
                .var("password", requestDto.getPassword())
                .build();
        emailSender.sendEmail(
                requestDto.getTo(),
                EmailTemplate.SEND_CREDENTIALS.getSubject(),
                content
        );
    }

    @Override
    public void sendAuthLink(SendAuthLinkEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_AUTH_LINK)
                .var("token", requestDto.getToken())
                .build();
        emailSender.sendEmail(
                requestDto.getTo(),
                EmailTemplate.SEND_AUTH_LINK.getSubject(),
                content
        );
    }

    @Override
    public void sendNewServiceRequest(SendNewServiceRequestEmailRequestDto requestDto) {
        var content = templateService.templateBuilder(EmailTemplate.SEND_NEW_SERVICE_REQUEST)
                .var("serviceRequestId", requestDto.getServiceRequestId())
                .var("contactPerson", requestDto.getContactPerson())
                .var("company", requestDto.getCompany())
                .build();
        emailSender.sendEmail(
                requestDto.getTo(),
                EmailTemplate.SEND_NEW_SERVICE_REQUEST.getSubject(),
                content
        );
    }
}
