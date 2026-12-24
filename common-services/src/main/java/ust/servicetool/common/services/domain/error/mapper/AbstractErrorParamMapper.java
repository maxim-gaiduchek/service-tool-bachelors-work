package ust.servicetool.common.services.domain.error.mapper;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import ust.servicetool.common.services.domain.error.ErrorParamEntityType;
import ust.servicetool.common.services.domain.error.dto.param.ErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.NamedBaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.NamedUuidBaseEntityErrorParamDto;
import ust.servicetool.common.services.domain.error.dto.param.ObjectErrorParamDto;
import ust.servicetool.common.services.utils.CustomStringUtils;
import io.vavr.control.Try;
import jakarta.annotation.PostConstruct;
import org.hibernate.Hibernate;
import org.mapstruct.Named;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * ErrorParamMapper is a dynamic registry-based mapper that converts arbitrary
 * Java objects into the appropriate {@link ErrorParamDto} subclasses for error responses.
 *
 * <p>This mapper allows error parameters to be serialized in a structured and
 * type-safe format (e.g., USER, GROUP, SCHEDULE), instead of relying on raw strings.
 *
 * <p>The mapping logic is built around a registry where entity types are associated
 * with converter functions.
 * The most specific compatible type is selected at runtime.
 *
 * <p><b>How it works:</b>
 * <ul>
 *     <li>During {@link #init()}, specific entity classes are registered together
 *         with functions that map them to the appropriate DTOs.</li>
 *     <li>{@link #mapToParamDto(Object, Class, Integer)} determines which mapping
 *         function should be applied by scanning the registry and finding the first
 *         type where {@code registeredType.isAssignableFrom(paramType)} is true.</li>
 *     <li>The resulting DTO is enriched with:
 *         <ul>
 *             <li>the index of the parameter,</li>
 *             <li>the normalized entity type name (converted from CamelCase to SNAKE_UPPER_CASE).</li>
 *         </ul>
 *     </li>
 *     <li>If no mapping is found or the parameter does not match the expected type,
 *         a generic {@link ObjectErrorParamDto} is generated.</li>
 * </ul>
 *
 * <p><b>How to extend:</b>
 * <ol>
 *     <li>Create a new ErrorParamDto subclass for your entity if needed.</li>
 *     <li>Add a MapStruct mapping method.</li>
 *     <li>Register the new type in {@link #init()} using {@link #register(Class, Function)}.</li>
 *     <li>The mapper will automatically start producing the new DTO format for the entity.</li>
 * </ol>
 *
 * <p><b>Important notes:</b>
 * <ul>
 *     <li>More specific types must be registered before base types
 *         (e.g., {@code Group.class} before {@code BaseEntity.class})
 *         to ensure correct resolution.</li>
 *     <li>The fallback mapping for {@code Object.class} should always be preserved.</li>
 *     <li>The mapper supports inheritance: if no exact match is found,
 *         the first assignable (parent) class in the registry is used.</li>
 * </ul>
 */
public class AbstractErrorParamMapper {

    private static final String NAME_FIELD = "name";

    /**
     * Registry of mapping functions.
     *
     * <p>Keys are entity classes.
     * Values are functions converting instances of those classes into {@link ErrorParamDto} objects.
     *
     * <p>Ordered (LinkedHashMap) to preserve a registration sequence —
     * the first compatible type wins during resolution.
     */
    private final Map<Class<?>, Function<Object, ErrorParamDto>> classToMappingFunction = new LinkedHashMap<>();

    /**
     * Initializes the mapping registry.
     *
     * <p>This method is executed once after bean construction and registers
     * all supported entity types together with their mapping functions.
     *
     * <p>To add support for a new entity type, register it here using {@link #register(Class, Function)}.
     */
    @PostConstruct
    private void init() {
        beforeInit();

        // base entities
        register(BaseEntity.class, this::mapBaseEntityToParamDto);
        register(UuidBaseEntity.class, this::mapUuidBaseEntityToParamDto);
        register(Object.class, this::mapObjectToParamDto);

        afterInit();
    }

    protected void beforeInit() {
    }

    protected void afterInit() {
    }

    /**
     * Registers a mapping function for a specific entity type.
     *
     * <p>The function is stored in a type-safe way: the input entity is cast to the correct type
     * before the mapping function is invoked.
     *
     * @param entityType     the class of the entity to map
     * @param mapperFunction the function that converts an instance of this type into a DTO
     * @param <T>            the entity type being registered
     */
    protected <T> void register(Class<T> entityType, Function<? super T, ? extends ErrorParamDto> mapperFunction) {
        classToMappingFunction.put(entityType, obj -> mapperFunction.apply(entityType.cast(obj)));
    }

    public ErrorParamDto mapToParamDto(Object param) {
        if (param == null) {
            return buildDefaultErrorParam(null);
        }
        var unproxiedParam = Hibernate.unproxy(param);
        return mapToParamDto(unproxiedParam, unproxiedParam.getClass(), null);
    }

    /**
     * Converts an arbitrary parameter object into an {@link ErrorParamDto}.
     *
     * <p>Logic flow:
     * <ol>
     *     <li>Verify that {@code param} is an instance of {@code paramType}.</li>
     *     <li>Find the first registered entity class that is assignable from {@code paramType}.</li>
     *     <li>Apply the associated mapping function.</li>
     *     <li>Set {@link ErrorParamEntityType#ENTITY} for entities and {@link ErrorParamEntityType#VALUE} otherwise,
     *         and the {@code entityClass} of the real (unproxied) runtime class.</li>
     *     <li>Attach the parameter index.</li>
     * </ol>
     *
     * <p>If the parameter is null or type validation fails, a default fallback {@link ObjectErrorParamDto}
     * is returned.
     *
     * @param param     the actual parameter passed into the error template
     * @param paramType the declared expected type
     * @param index     index of the parameter inside the template
     * @return populated {@link ErrorParamDto} instance matching the resolved entity type
     */
    public ErrorParamDto mapToParamDto(Object param, Class<?> paramType, Integer index) {
        if (param == null || !paramType.isInstance(param)) {
            return buildDefaultErrorParam(index);
        }
        var mapper = classToMappingFunction.entrySet().stream()
                .filter(entry -> entry.getKey().isAssignableFrom(paramType))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(this::mapObjectToParamDto);
        var errorParamDto = Optional.ofNullable(mapper.apply(param))
                .orElseGet(this::mapEmptyObjectToParamDto);
        errorParamDto.setEntityType(isEntity(param) ? ErrorParamEntityType.ENTITY : ErrorParamEntityType.VALUE);
        errorParamDto.setEntityClass(mapParamEntityTypeToString(param));
        errorParamDto.setIndex(index);
        return errorParamDto;
    }

    private boolean isEntity(Object param) {
        return param instanceof BaseEntity || param instanceof UuidBaseEntity;
    }

    /**
     * Converts the runtime class name (CamelCase) of a mapped parameter
     * into SNAKE_UPPER_CASE representation.
     *
     * <p>Used to populate {@code entityClass} fields for generic DTOs.
     *
     * @param param parameter object whose class name is converted
     * @return formatted class name compatible with API naming conventions
     */
    @Named("mapParamEntityTypeToString")
    protected String mapParamEntityTypeToString(Object param) {
        var paramClass = param instanceof Enum<?> enumParam ? enumParam.getDeclaringClass() : Hibernate.getClass(param);
        return CustomStringUtils.camelCaseToSnakeUpperCase(paramClass.getSimpleName());
    }

    /**
     * Attempts to retrieve the value of the "name" field from the given object.
     *
     * <p>Used primarily for {@link BaseEntity} fallback mapping when no explicit
     * MapStruct DTO mapping exists for the concrete entity.
     *
     * <p>This method uses reflection safely via {@link Try} to avoid exceptions.
     *
     * @param object target object to inspect
     * @return value of the "name" field or {@code null} if the field does not exist or is inaccessible
     */
    @Named("tryToFetchNameFieldValue")
    protected String tryToFetchNameFieldValue(Object object) {
        return Try.of(() -> {
                    var unproxiedObject = Hibernate.unproxy(object);
                    var field = unproxiedObject.getClass().getDeclaredField(NAME_FIELD);
                    field.setAccessible(true);
                    return field.get(unproxiedObject).toString();
                })
                .getOrElse(() -> null);
    }

    /**
     * Creates a fallback {@link ErrorParamDto} for cases when:
     * <ul>
     *     <li>the parameter is null,</li>
     *     <li>the parameter type does not match its declared type,</li>
     *     <li>no mapping function can be applied.</li>
     * </ul>
     *
     * <p>Always returns a generic {@link ObjectErrorParamDto}
     * with entityType {@link ErrorParamEntityType#VALUE}.
     *
     * @param index index of the parameter
     * @return default DTO for unmatched values
     */
    private ErrorParamDto buildDefaultErrorParam(Integer index) {
        var errorParamDto = mapEmptyObjectToParamDto();
        errorParamDto.setEntityType(ErrorParamEntityType.VALUE);
        errorParamDto.setIndex(index);
        return errorParamDto;
    }

    private ObjectErrorParamDto mapEmptyObjectToParamDto() {
        return ObjectErrorParamDto.builder().build();
    }

    protected NamedBaseEntityErrorParamDto mapBaseEntityToParamDto(BaseEntity baseEntity) {
        if (baseEntity == null) {
            return null;
        }
        return NamedBaseEntityErrorParamDto.builder()
                .id(baseEntity.getId())
                .name(tryToFetchNameFieldValue(baseEntity))
                .build();
    }

    protected NamedUuidBaseEntityErrorParamDto mapUuidBaseEntityToParamDto(UuidBaseEntity uuidBaseEntity) {
        if (uuidBaseEntity == null) {
            return null;
        }
        return NamedUuidBaseEntityErrorParamDto.builder()
                .id(uuidBaseEntity.getId())
                .name(tryToFetchNameFieldValue(uuidBaseEntity))
                .build();
    }

    protected NamedBaseEntityErrorParamDto mapNamedToParamDto(Long id, String name, Boolean deleted) {
        if (id == null && name == null && deleted == null) {
            return null;
        }
        return NamedBaseEntityErrorParamDto.builder()
                .id(id)
                .name(name)
                .deleted(deleted)
                .build();
    }

    protected NamedBaseEntityErrorParamDto mapNamedToParamDto(Long id, String name) {
        if (id == null && name == null) {
            return null;
        }
        return NamedBaseEntityErrorParamDto.builder()
                .id(id)
                .name(name)
                .build();
    }

    protected ObjectErrorParamDto mapObjectToParamDto(Object object) {
        if (object == null) {
            return mapEmptyObjectToParamDto();
        }
        return ObjectErrorParamDto.builder()
                .value(Objects.toString(object))
                .build();
    }
}
