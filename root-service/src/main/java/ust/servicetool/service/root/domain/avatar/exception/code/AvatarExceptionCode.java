package ust.servicetool.service.root.domain.avatar.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AvatarExceptionCode implements ExceptionCode {

    IMAGE_UPLOADING_ERROR("ROOT-AVT-001", "Cannot upload avatar image"),
    INVALID_IMAGE("ROOT-AVT-002", "Uploaded file is not a supported image"),
    IMAGE_RESOLUTION_TOO_LARGE("ROOT-AVT-003", "Uploaded image has more than {} pixels"),
    ;

    private final String code;
    private final String description;
}
