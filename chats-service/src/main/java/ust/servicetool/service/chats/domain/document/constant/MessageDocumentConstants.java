package ust.servicetool.service.chats.domain.document.constant;

import lombok.experimental.UtilityClass;

import java.time.Duration;
import java.util.Set;

@UtilityClass
public class MessageDocumentConstants {

    public static final int MAX_MESSAGE_DOCUMENTS = 10;

    public static final long MAX_IMAGE_SIZE = 20L * 1024 * 1024;
    public static final long MAX_FILE_SIZE = 512L * 1024 * 1024;
    public static final long MAX_VIDEO_SIZE = 2L * 1024 * 1024 * 1024;
    public static final long MAX_POSTER_SIZE = 2L * 1024 * 1024;

    public static final Set<String> IMAGE_CONTENT_TYPES = Set.of("image/png", "image/jpeg", "image/gif", "image/webp",
            "image/bmp", "image/avif");
    public static final Set<String> VIDEO_CONTENT_TYPES = Set.of("video/mp4", "video/webm", "video/quicktime");
    public static final Set<String> POSTER_CONTENT_TYPES = Set.of("image/jpeg", "image/webp");

    public static final Duration UNPROCESSED_MESSAGE_LIFETIME = Duration.ofHours(24);
}
