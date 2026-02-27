package com.sb.cm.ufs.cash.util;

import lombok.experimental.UtilityClass;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

@UtilityClass
public class StringUtils {

    private static String REGEX_FIND_WORD="(?i).*\\b?%s\\b?.*";

    public static boolean containsWord(String text, String word) {
        String regex = String.format(REGEX_FIND_WORD, Pattern.quote(word));
        return text.matches(regex);
    }

    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }

    public static <T> T setStringFieldsToUtf8(T obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.getType().isAssignableFrom(String.class)) {
                field.setAccessible(true);
                try {
                    field.set(obj, new String(((String) field.get(obj)).getBytes(), StandardCharsets.UTF_8));
                } catch (Exception ignored) {

                }
            }
        }
        return obj;
    }

    public static String removeExt(String fileName) {
        if (fileName.contains(".")) {
            return fileName.substring(0, fileName.lastIndexOf("."));
        } else {
            return fileName;
        }
    }
}
