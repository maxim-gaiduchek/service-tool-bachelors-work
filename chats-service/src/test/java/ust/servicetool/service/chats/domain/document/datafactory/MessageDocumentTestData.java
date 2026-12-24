package ust.servicetool.service.chats.domain.document.datafactory;

import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotification;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotificationRecord;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;

import java.util.UUID;

public final class MessageDocumentTestData {

    private static final String S3_EVENT_TEMPLATE = """
            {
              "Records": [
                {
                  "eventVersion": "2.1",
                  "eventSource": "aws:s3",
                  "awsRegion": "eu-central-1",
                  "eventTime": "2026-10-27T10:00:00.000Z",
                  "eventName": "%s",
                  "s3": {
                    "s3SchemaVersion": "1.0",
                    "bucket": {"name": "test-bucket", "arn": "arn:aws:s3:::test-bucket"},
                    "object": {"key": "%s", "size": %d, "sequencer": "0001"}
                  }
                }
              ]
            }
            """;

    private MessageDocumentTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static MessageDocumentDto createTestMessageDocumentDto(String fileName, long size, String contentType) {
        return MessageDocumentDto.builder()
                .temporaryId(UUID.randomUUID())
                .fileName(fileName)
                .size(size)
                .contentType(contentType)
                .build();
    }

    public static MessageDocumentDto createTestVideoMessageDocumentDto(String fileName, long size) {
        return MessageDocumentDto.builder()
                .temporaryId(UUID.randomUUID())
                .fileName(fileName)
                .size(size)
                .contentType("video/mp4")
                .width(1920)
                .height(1080)
                .duration(12.5)
                .posterSize(2048L)
                .posterContentType("image/jpeg")
                .uploadInParts(true)
                .build();
    }

    public static String createTestS3EventJson(String eventName, String key, long size) {
        return S3_EVENT_TEMPLATE.formatted(eventName, key, size);
    }

    public static S3EventNotificationRecord createTestS3EventRecord(String eventName, String key, long size) {
        return S3EventNotification.fromJson(createTestS3EventJson(eventName, key, size)).getRecords().getFirst();
    }
}
