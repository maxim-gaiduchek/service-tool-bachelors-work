package ust.servicetool.service.root.domain.avatar.datafactory;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.service.root.domain.avatar.Avatar;
import ust.servicetool.service.root.domain.avatar.AvatarItem;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.user.User;

public final class AvatarTestData {

    private AvatarTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Avatar createTestAvatar(User user) {
        var avatar = Avatar.builder()
                .user(user)
                .build();
        for (var avatarSize : AvatarSize.values()) {
            avatar.getItems().add(AvatarItem.builder()
                    .avatar(avatar)
                    .avatarSize(avatarSize)
                    .document(createTestAvatarDocument(user, avatarSize))
                    .build());
        }
        return avatar;
    }

    private static Document createTestAvatarDocument(User user, AvatarSize avatarSize) {
        var name = "avatar-%d-%s.png".formatted(user.getId(), avatarSize);
        return Document.builder()
                .name(name)
                .fileName(name)
                .s3ObjectName("users/" + name)
                .size(1L)
                .contentType("image/png")
                .documentType(DocumentType.IMAGE)
                .accessType(DocumentAccessType.PUBLIC_READ)
                .build();
    }
}
