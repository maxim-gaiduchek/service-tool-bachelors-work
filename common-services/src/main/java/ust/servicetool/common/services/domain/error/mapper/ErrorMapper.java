package ust.servicetool.common.services.domain.error.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.error.dto.ErrorDto;
import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Setter;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeforeMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Mapper(config = DefaultMapperConfiguration.class)
public abstract class ErrorMapper {

    @Setter(onMethod_ = {@Autowired})
    private ErrorDeveloperDescriptionMapper errorDeveloperDescriptionMapper;

    @Mapping(target = "statusCode", source = "httpStatus")
    public abstract ErrorDto buildErrorDto(ExceptionCode exceptionCode, HttpStatus httpStatus);

    @Mapping(target = "code", source = "exception.exceptionCode.code")
    @Mapping(target = "description", source = "exception.exceptionCode.description")
    @Mapping(target = "params", source = "exception.params")
    public abstract ErrorDto buildErrorDto(AbstractException exception);

    @Mapping(target = "statusCode", source = "httpStatus")
    @Mapping(target = "code", source = "exception.exceptionCode.code")
    @Mapping(target = "description", source = "exception.exceptionCode.description")
    @Mapping(target = "params", source = "exception.params")
    public abstract ErrorDto buildErrorDto(AbstractException exception, HttpStatus httpStatus);

    @Mapping(target = "statusCode", source = "httpStatus")
    @Mapping(target = "errors", source = "exception")
    public abstract ErrorDto buildErrorDto(MethodArgumentNotValidException exception, ExceptionCode exceptionCode,
                                           HttpStatus httpStatus);

    @Mapping(target = "statusCode", source = "httpStatus")
    @Mapping(target = "errors", source = "bindingResult")
    public abstract ErrorDto buildErrorDto(BindingResult bindingResult, ExceptionCode exceptionCode,
                                           HttpStatus httpStatus);

    public abstract ErrorDto buildErrorDto(String code, String description, HttpStatus httpStatus);

    protected String fetchStatusCode(HttpStatus httpStatus) {
        return Optional.ofNullable(httpStatus)
                .map(HttpStatus::toString)
                .orElse(null);
    }

    protected List<ErrorParamDto> buildParams(ErrorParamDto[] params) {
        return IntStream.range(0, params.length)
                .mapToObj(index -> {
                    var param = params[index];
                    if (param.getIndex() == null) {
                        param.setIndex(index);
                    }
                    return param;
                })
                .toList();
    }

    protected Map<String, List<String>> buildArgumentErrors(MethodArgumentNotValidException exception) {
        return buildArgumentErrors(exception.getBindingResult());
    }

    protected Map<String, List<String>> buildArgumentErrors(BindingResult bindingResult) {
        return bindingResult.getAllErrors().stream()
                .collect(Collectors.groupingBy(this::fetchErrorObjectName,
                        Collectors.mapping(ObjectError::getDefaultMessage, Collectors.toList())));
    }

    private String fetchErrorObjectName(ObjectError objectError) {
        if (objectError instanceof FieldError fieldError) {
            return fieldError.getField();
        }
        return objectError.getObjectName();
    }

    @BeforeMapping
    protected void enrichWithTimestamp(@MappingTarget ErrorDto errorDto) {
        errorDto.setTimestamp(ZonedDateTime.now());
    }

    @AfterMapping
    protected void enrichWithDeveloperDescription(@MappingTarget ErrorDto errorDto) {
        var description = errorDto.getDescription();
        var paramDtos = errorDto.getParams();
        var developerDescription = errorDeveloperDescriptionMapper.getDeveloperDescription(description, paramDtos);
        errorDto.setDeveloperDescription(developerDescription);
    }
}
