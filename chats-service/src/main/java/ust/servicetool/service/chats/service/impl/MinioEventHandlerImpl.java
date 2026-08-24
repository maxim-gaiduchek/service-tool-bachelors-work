package ust.servicetool.service.chats.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.document.domain.event.minio.dto.MinioEventDto;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.service.MinioEventHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioEventHandlerImpl implements MinioEventHandler {

    private final MessageService messageService;

    @Value("${minio.bucket.name}")
    private String bucketName;

    private final List<HandlerRule> handlers = new ArrayList<>();

    @PostConstruct
    private void init() {
        handlers.add(
                HandlerRule.of(
                        "s3:ObjectCreated:Put",
                        buildMessageDocumentKeyRegex(),
                        this::handlePutMessageDocument
                )
        );
    }

    @Override
    public void handle(MinioEventDto event) {
        handlers.stream()
                .filter(handler -> handler.matches(event))
                .findFirst()
                .ifPresent(handler -> handler.handle(event));
    }

    private String buildMessageDocumentKeyRegex() {
        return "^" + Pattern.quote(bucketName) + "/chats/[^/]+/messages/[^/]+/documents/[^/]+/[^/]+/[^/]+$";
    }

    private void handlePutMessageDocument(MinioEventDto event) {
        // TODO check if multiple records do something
        CollectionUtils.emptyIfNull(event.getRecords())
                .forEach(eventRecord -> messageService.setMessageDocumentProcessedAndSend(event, eventRecord));
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private static class HandlerRule {

        private final Pattern eventNamePattern;
        private final Pattern keyPattern;
        private final Consumer<MinioEventDto> handler;

        static HandlerRule of(
                String eventNameRegex,
                String keyRegex,
                Consumer<MinioEventDto> handler
        ) {
            return new HandlerRule(
                    eventNameRegex != null ? Pattern.compile(eventNameRegex) : null,
                    keyRegex != null ? Pattern.compile(keyRegex) : null,
                    handler
            );
        }

        boolean matches(MinioEventDto event) {
            return matches(eventNamePattern, event.getEventName())
                   && matches(keyPattern, event.getKey());
        }

        private static boolean matches(Pattern pattern, String value) {
            return pattern == null || (value != null && pattern.matcher(value).matches());
        }

        void handle(MinioEventDto event) {
            handler.accept(event);
        }
    }
}
