package ust.servicetool.service.root.domain.company.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CompanyDtoTest {

    private static final int MAX_LENGTH = 255;
    private static final String FIELD = "registrationNumber";

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    private static Stream<Class<?>> groups() {
        return Stream.of(CreateGroup.class, UpdateGroup.class);
    }

    @ParameterizedTest
    @MethodSource("groups")
    void registrationNumber_shouldBeValid_whenItIsNull(Class<?> group) {
        var dto = CompanyDto.builder().registrationNumber(null).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("groups")
    void registrationNumber_shouldBeValid_whenItIsBlank(Class<?> group) {
        var dto = CompanyDto.builder().registrationNumber(" ").build();

        assertThat(validator.validateProperty(dto, FIELD, group)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("groups")
    void registrationNumber_shouldBeValid_whenLengthIsMax(Class<?> group) {
        var dto = CompanyDto.builder().registrationNumber("1".repeat(MAX_LENGTH)).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("groups")
    void registrationNumber_shouldBeInvalid_whenLengthExceedsMax(Class<?> group) {
        var dto = CompanyDto.builder().registrationNumber("1".repeat(MAX_LENGTH + 1)).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).hasSize(1);
    }
}
