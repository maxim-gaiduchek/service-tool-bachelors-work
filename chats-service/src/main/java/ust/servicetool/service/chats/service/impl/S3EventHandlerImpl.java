package ust.servicetool.service.chats.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotification;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotificationRecord;
import ust.servicetool.common.services.sqs.service.S3EventHandler;
import ust.servicetool.service.chats.domain.message.service.MessageService;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3EventHandlerImpl implements S3EventHandler {

    private static final String MESSAGE_DOCUMENT_KEY_PATTERN = "^chats/[^/]+/messages/[^/]+/documents/[^/]+/[^/]+/[^/]+$";

    private final MessageService messageService;

    private final List<HandlerRule> handlers = new ArrayList<>();

    @PostConstruct
    private void init() {
        handlers.add(
                HandlerRule.of(
                        "ObjectCreated:(Put|CompleteMultipartUpload)",
                        MESSAGE_DOCUMENT_KEY_PATTERN,
                        this::handlePutMessageDocument
                )
        );
    }

    @Override
    public void handle(String eventJson) {
        var event = S3EventNotification.fromJson(eventJson);
        CollectionUtils.emptyIfNull(event.getRecords())
                .forEach(eventRecord -> handlers.stream()
                        .filter(handler -> handler.matches(eventRecord))
                        .findFirst()
                        .ifPresent(handler -> handler.handle(eventRecord)));
    }

    private void handlePutMessageDocument(S3EventNotificationRecord eventRecord) {
        messageService.setMessageDocumentProcessedAndSend(eventRecord);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private static class HandlerRule {

        private final Pattern eventNamePattern;
        private final Pattern keyPattern;
        private final Consumer<S3EventNotificationRecord> handler;

        static HandlerRule of(String eventNameRegex, String keyRegex, Consumer<S3EventNotificationRecord> handler) {
            return new HandlerRule(
                    eventNameRegex != null ? Pattern.compile(eventNameRegex) : null,
                    keyRegex != null ? Pattern.compile(keyRegex) : null,
                    handler
            );
        }

        boolean matches(S3EventNotificationRecord event) {
            return matches(eventNamePattern, event.getEventName())
                   && matches(keyPattern, event.getS3().getObject().getKey());
        }

        private static boolean matches(Pattern pattern, String value) {
            return pattern == null || (value != null && pattern.matcher(value).matches());
        }

        void handle(S3EventNotificationRecord eventRecord) {
            handler.accept(eventRecord);
        }
    }
}
