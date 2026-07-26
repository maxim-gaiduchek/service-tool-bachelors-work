package ust.servicetool.service.root.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SerializationUtils {

    private final ObjectMapper objectMapper;

    public String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException("Error during JSON serialization", e);
        }
    }

    public <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            log.error("Error during JSON deserialization", e);
            return null;
        }
    }

    public JsonNode toJsonNode(Object object) {
        return objectMapper.valueToTree(object);
    }

    public <T> T fromJsonNodeToObject(JsonNode jsonNode, Class<T> clazz) {
        try {
            return objectMapper.treeToValue(jsonNode, clazz);
        } catch (Exception e) {
            log.info("Error converting JsonNode to object: {}", clazz.getSimpleName());
            return null;
        }
    }

    public <T> List<T> fromJsonNodeToMap(JsonNode jsonNode, TypeReference<List<T>> typeReference) {
        try {
            return objectMapper.readValue(jsonNode.traverse(), typeReference);
        } catch (Exception e) {
            log.info("Error converting JsonNode to object: {}", e.getClass().getSimpleName());
            return null;
        }
    }
}
