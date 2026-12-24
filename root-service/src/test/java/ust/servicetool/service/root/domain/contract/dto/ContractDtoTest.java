package ust.servicetool.service.root.domain.contract.dto;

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

class ContractDtoTest {

    private static final int MAX_LENGTH = 255;
    private static final String FIELD = "contractNumber";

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
    void contractNumber_shouldBeInvalid_whenItIsNull(Class<?> group) {
        var dto = ContractDto.builder().contractNumber(null).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).hasSize(1);
    }

    @ParameterizedTest
    @MethodSource("groups")
    void contractNumber_shouldBeInvalid_whenItIsBlank(Class<?> group) {
        var dto = ContractDto.builder().contractNumber(" ").build();

        assertThat(validator.validateProperty(dto, FIELD, group)).hasSize(1);
    }

    @ParameterizedTest
    @MethodSource("groups")
    void contractNumber_shouldBeValid_whenLengthIsMax(Class<?> group) {
        var dto = ContractDto.builder().contractNumber("1".repeat(MAX_LENGTH)).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("groups")
    void contractNumber_shouldBeInvalid_whenLengthExceedsMax(Class<?> group) {
        var dto = ContractDto.builder().contractNumber("1".repeat(MAX_LENGTH + 1)).build();

        assertThat(validator.validateProperty(dto, FIELD, group)).hasSize(1);
    }
}
