package ust.servicetool.service.chats.domain.message;

import java.util.EnumSet;
import java.util.Set;

public enum MessageType {

    TEXT,
    MEDIA,
    FILE,
    SYSTEM,
    ;

    public static final Set<MessageType> TYPES_WITH_FILES = EnumSet.of(MessageType.MEDIA, MessageType.FILE);
}
