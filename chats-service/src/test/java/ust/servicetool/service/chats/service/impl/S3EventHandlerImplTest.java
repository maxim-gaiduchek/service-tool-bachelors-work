package ust.servicetool.service.chats.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ust.servicetool.service.chats.domain.message.service.MessageService;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static ust.servicetool.service.chats.domain.document.datafactory.MessageDocumentTestData.createTestS3EventJson;

@ExtendWith(MockitoExtension.class)
class S3EventHandlerImplTest {

    private static final String DOCUMENT_KEY = "chats/%s/messages/%s/documents/1/folder/clip.mp4"
            .formatted(UUID.randomUUID(), UUID.randomUUID());
    private static final String POSTER_KEY = "chats/%s/messages/%s/documents/1/folder/posters/poster.jpeg"
            .formatted(UUID.randomUUID(), UUID.randomUUID());

    @Mock
    private MessageService messageService;

    private S3EventHandlerImpl s3EventHandler;

    @BeforeEach
    void setUp() {
        s3EventHandler = new S3EventHandlerImpl(messageService);
        ReflectionTestUtils.invokeMethod(s3EventHandler, "init");
    }

    @Test
    void handle_shouldProcessMessageDocument_whenObjectIsPut() {
        s3EventHandler.handle(createTestS3EventJson("ObjectCreated:Put", DOCUMENT_KEY, 1024L));

        verify(messageService).setMessageDocumentProcessedAndSend(
                argThat(eventRecord -> DOCUMENT_KEY.equals(eventRecord.getS3().getObject().getKey())));
    }

    @Test
    void handle_shouldProcessMessageDocument_whenMultipartUploadIsCompleted() {
        s3EventHandler.handle(createTestS3EventJson("ObjectCreated:CompleteMultipartUpload", DOCUMENT_KEY, 1024L));

        verify(messageService).setMessageDocumentProcessedAndSend(
                argThat(eventRecord -> DOCUMENT_KEY.equals(eventRecord.getS3().getObject().getKey())));
    }

    @Test
    void handle_shouldIgnoreEvent_whenPosterIsUploaded() {
        s3EventHandler.handle(createTestS3EventJson("ObjectCreated:Put", POSTER_KEY, 1024L));

        verify(messageService, never()).setMessageDocumentProcessedAndSend(any());
    }

    @Test
    void handle_shouldIgnoreEvent_whenObjectIsCopied() {
        s3EventHandler.handle(createTestS3EventJson("ObjectCreated:Copy", DOCUMENT_KEY, 1024L));

        verify(messageService, never()).setMessageDocumentProcessedAndSend(any());
    }
}
