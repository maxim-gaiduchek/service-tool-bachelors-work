package ust.servicetool.service.root.domain.avatar;

import ust.servicetool.service.root.domain.Sizable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AvatarSize implements Sizable {

    ORIGINAL("Original", false, null, null),
    BIG("Big", true, 400, 400),
    MEDIUM("Medium", true, 80, 80),
    SMALL("Small", true, 56, 56),
    ;

    private final String sizeName;
    private final boolean sizable;
    private final Integer width;
    private final Integer height;

    public String getSizeCode() {
        return sizeName.toLowerCase().replace(" ", "_");
    }
}
