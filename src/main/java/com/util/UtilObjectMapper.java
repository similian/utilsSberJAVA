package com.sb.cm.ufs.cash.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sb.cm.cash.domain.audit.AuditedObject;
import com.sb.cm.cash.domain.log.LoggedObject;
import com.sb.cm.cash.domain.log.MaskedFields;
import com.sb.cm.ufs.cash.exception.SbertCashRuntimeException;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Утилитный клас для работы с запросами и ответами
 */
@Component
public final class UtilObjectMapper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .disable(DeserializationFeature.UNWRAP_ROOT_VALUE)
            .disable(SerializationFeature.WRAP_ROOT_VALUE)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .registerModule(new Jdk8Module())
            .registerModule(new JavaTimeModule())
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .registerModule(new SimpleModule()
            );

    public static final ObjectWriter OBJECT_WRITER = OBJECT_MAPPER.writer();

    private static final Map<String, MaskedFields> MASKED_FIELDS = new HashMap<>();

    /**
     * Преобразование запроса в строку json
     */
    public String mapToString(Object request) {
        try {
            return OBJECT_MAPPER.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            throw new SbertCashRuntimeException(e.getMessage());
        }
    }

    public <T> T mapToObject(String value, Class<T> objectClass) {
        try {
            return OBJECT_MAPPER.readValue(value, objectClass);
        } catch (JsonProcessingException e) {
            throw new SbertCashRuntimeException(e.getMessage());
        }
    }

    public static JsonNode toLoggedJson(LoggedObject object) {
        return mask(escape(object != null ? object.toLoggedJson(OBJECT_MAPPER) : null));
    }

    public static String toLoggedString(LoggedObject object) {
        return toJsonString(toLoggedJson(object));
    }

    public static JsonNode toAuditedJson(AuditedObject object) {
        return escape(object != null ? object.toAuditedJson(OBJECT_MAPPER) : null);
    }

    public static String toAuditedString(AuditedObject object) {
        return toJsonString(toAuditedJson(object));
    }

    public static String toJsonString(JsonNode jsonNode) {
        return toJsonString(OBJECT_WRITER, jsonNode);
    }

    // Проходит по json дереву и заменяет у текстовых полей спец символы \r\n
    public static JsonNode escape(JsonNode jsonNode) {
        process(jsonNode, (parent, fieldName, child) -> {
            if (child.isTextual() && StringUtils.isNotEmpty(child.asText())) {
                parent.replace(fieldName, TextNode.valueOf(child.asText().replace("\r", "").replace("\n", " ")));
            }
        });

        return jsonNode;
    }

    static String toJsonString(ObjectWriter writer, JsonNode jsonNode) {
        try {
            return writer.writeValueAsString(jsonNode);
        } catch (JsonProcessingException e) {
            throw new SbertCashRuntimeException("Ошибка создания строкового представления json ", e);
        }

    }

    // Проходит по json дереву и маскирует поля (@see MaskedFields)
    public static JsonNode mask(JsonNode jsonNode) {
        process(jsonNode, (parent, propertyName, child) -> {
            MaskedFields maskedField = MASKED_FIELDS.get(propertyName);
            if (maskedField != null) {
                String maskedValue = maskedField.mask(child.asText());
                parent.replace(propertyName, TextNode.valueOf(maskedValue));
            }
        });

        return jsonNode;
    }

    // Проходит по json дереву и заменяет указанные поля на NullNode
    public static JsonNode exclude(JsonNode jsonNode, String... propertyNames) {
        process(jsonNode, (parent, propertyName, child) -> {
            if (ArrayUtils.contains(propertyNames, propertyName)) {
                parent.replace(propertyName, NullNode.getInstance());
            }
        });

        return jsonNode;
    }

    private static void process(JsonNode jsonNode, JsonNodeVisitor visitor) {
        if (jsonNode == null) {
            return;
        }

        if (jsonNode.isArray()) {
            for (JsonNode item : jsonNode) {
                process(item, visitor);
            }
        } else {
            Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> jsonField = fields.next();
                JsonNode node = jsonField.getValue();
                if (node.isObject()) {
                    process(node, visitor);
                } else if (node.isArray()) {
                    for (JsonNode item : node) {
                        process(item, visitor);
                    }
                } else if (node.isValueNode()) {
                    visitor.visit((ObjectNode) jsonNode, jsonField.getKey(), node);
                }
            }
        }
    }

    @FunctionalInterface
    private interface JsonNodeVisitor {
        void visit(ObjectNode parent, String propertyName, JsonNode child);
    }

}

