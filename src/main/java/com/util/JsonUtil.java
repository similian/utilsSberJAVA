package com.sb.cm.ufs.cash.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;
import com.jayway.jsonpath.internal.JsonFormatter;
import com.sb.cm.ufs.cash.enums.masking.DefaultMask;
import com.sb.cm.ufs.cash.enums.masking.Masking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JsonUtil {
    private static ObjectMapper mapper;
    private static final Map<String, Masking> defaultMaskFields = Arrays.stream(DefaultMask.values())
            .collect(Collectors.toMap(DefaultMask::getName, DefaultMask::getMasking));

    private JsonUtil() {
    }

    @Autowired
    public void setMapper(ObjectMapper objectMapper) {
        JsonUtil.mapper = objectMapper;
    }

    public static String getPrettyJsonWithCustomMapper(Object body, ObjectMapper objectMapper) {
        try {
            return "\n".concat(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(body));
        } catch (JsonProcessingException e) {
            return "JsonProcessingException: Ошибка парсинга json-содержимого: " + e;
        }
    }

    public static String getPrettyJson(Object body) {
        try {
            return "\n".concat(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(body));
        } catch (JsonProcessingException e) {
            return "JsonProcessingException: Ошибка парсинга json-содержимого: " + e;
        }
    }

    public static String getPlainJson(Object body) {
        try {
            return mapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            return "JsonProcessingException: Ошибка парсинга json-содержимого: " + e;
        }
    }

    public static String getPrettyJsonWithMask(Object body) {
        try {
            String plainJsonString = getPlainJsonWithMask(body, null, null);
            return JsonFormatter.prettyPrint(plainJsonString);
        } catch (Exception e) {
            return "Ошибка парсинга и маскирования json-содержимого: " + e;
        }
    }

    public static String getPrettyJsonWithMask(Object body, Map<String, Masking> maskingFields, ObjectMapper customMapper) {
        try {
            String plainJsonString = getPlainJsonWithMask(body, maskingFields, customMapper);
            return JsonFormatter.prettyPrint(plainJsonString);
        } catch (Exception e) {
            return "Ошибка парсинга и маскирования json-содержимого: " + e;
        }
    }

    public static String getPlainJsonWithMask(Object body, Map<String, Masking> customMaskingFields, ObjectMapper customMapper) {
        try {
            var configuration = Configuration.builder().options(Option.SUPPRESS_EXCEPTIONS).build();
            ObjectMapper objectMapper = customMapper == null ? mapper : customMapper;
            DocumentContext context = JsonPath.parse(objectMapper.writeValueAsString(body), configuration);
            Map<String, Masking> maskingFields = customMaskingFields == null ? defaultMaskFields : customMaskingFields;

            for (Map.Entry<String, Masking> maskingEntry : maskingFields.entrySet()) {
                String jsonPath = maskingEntry.getKey();
                var masking = maskingEntry.getValue();
                context.map(jsonPath, (currentValue, configuration1) -> MaskUtils.maskValue(currentValue, masking));
            }
            return context.jsonString();
        } catch (Exception e) {
            return "Ошибка парсинга и маскирования json-содержимого: " + e;
        }
    }


}
