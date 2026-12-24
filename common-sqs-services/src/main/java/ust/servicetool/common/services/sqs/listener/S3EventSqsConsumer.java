package ust.servicetool.common.services.sqs.listener;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import ust.servicetool.common.services.sqs.service.S3EventHandler;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "aws.sqs.s3-events-consumer-enabled", havingValue = "true", matchIfMissing = true)
public class S3EventSqsConsumer {

    private static final int MAX_NUMBER_OF_MESSAGES = 10;
    private static final int WAIT_TIME_SECONDS = 20;
    private static final int VISIBILITY_TIMEOUT_SECONDS = 60;
    private static final Duration INITIAL_ERROR_BACKOFF = Duration.ofSeconds(1);
    private static final Duration MAX_ERROR_BACKOFF = Duration.ofMinutes(1);

    private final SqsClient sqsClient;
    private final S3EventHandler s3EventHandler;

    @Value("${aws.sqs.s3-events-queue-url}")
    private String queueUrl;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @PostConstruct
    private void start() {
        executorService.submit(this::poll);
    }

    @PreDestroy
    private void stop() {
        executorService.shutdownNow();
    }

    private void poll() {
        var errorBackoff = INITIAL_ERROR_BACKOFF;
        while (!Thread.currentThread().isInterrupted()) {
            try {
                var request = ReceiveMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .maxNumberOfMessages(MAX_NUMBER_OF_MESSAGES)
                        .waitTimeSeconds(WAIT_TIME_SECONDS)
                        .visibilityTimeout(VISIBILITY_TIMEOUT_SECONDS)
                        .build();
                var messages = sqsClient
                        .receiveMessage(request)
                        .messages();
                messages.forEach(this::processMessage);
                errorBackoff = INITIAL_ERROR_BACKOFF;
            } catch (Exception e) {
                log.error("Failed to poll SQS queue, next attempt in {}", errorBackoff, e);
                sleep(errorBackoff);
                errorBackoff = nextBackoff(errorBackoff);
            }
        }
    }

    private static Duration nextBackoff(Duration backoff) {
        var doubled = backoff.multipliedBy(2);
        return doubled.compareTo(MAX_ERROR_BACKOFF) > 0 ? MAX_ERROR_BACKOFF : doubled;
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processMessage(Message message) {
        try {
            log.info("Received S3 event from SQS: messageId={}", message.messageId());
            log.debug("S3 event body: messageId={}, body={}", message.messageId(), message.body());
            s3EventHandler.handle(message.body());
            sqsClient.deleteMessage(
                    DeleteMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .receiptHandle(message.receiptHandle())
                            .build()
            );
            log.info("Successfully processed and deleted SQS message: messageId={}", message.messageId());
        } catch (Exception e) {
            log.error("Failed to process SQS message: messageId={}", message.messageId(), e);
        }
    }
}
