package ust.servicetool.service.chats.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ust.servicetool.service.chats.domain.document.constant.MessageDocumentConstants;
import ust.servicetool.service.chats.domain.message.service.MessageService;

import java.time.ZonedDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class UnprocessedMessagesCleanupScheduler {

    private final MessageService messageService;

    @Scheduled(cron = "${chats.messages.unprocessed-cleanup-cron:0 0 * * * *}")
    public void deleteUnprocessedMessages() {
        var createdBefore = ZonedDateTime.now().minus(MessageDocumentConstants.UNPROCESSED_MESSAGE_LIFETIME);
        var deletedCount = messageService.deleteUnprocessedMessagesCreatedBefore(createdBefore);
        if (deletedCount > 0) {
            log.info("Deleted {} unprocessed messages created before {}", deletedCount, createdBefore);
        }
    }
}
