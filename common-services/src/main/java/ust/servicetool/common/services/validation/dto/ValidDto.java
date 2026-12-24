package ust.servicetool.common.services.validation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ValidDto {

    private Boolean valid;

    public static ValidDto ofTrue() {
        return ValidDto.builder().valid(true).build();
    }

    public static ValidDto ofFalse() {
        return ValidDto.builder().valid(false).build();
    }

    public static ValidDto ofNull() {
        return ValidDto.builder().valid(null).build();
    }

    public static ValidDto of(Boolean valid) {
        return ValidDto.builder().valid(valid).build();
    }
}
