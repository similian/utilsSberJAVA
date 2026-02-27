package com.sb.cm.ufs.cash.util.encoding;

import javax.validation.constraints.NotNull;

public interface EncodingUtils {
    String UNSUPPORTED_ENCODING_ERROR = "Неподдерживаемая кодировка: ";
    String MISSING_ENCODING_FIELD_ERROR_PATTERN = "В файле отсутствует значение поля \"%s\"";
    String ENCODING_DOES_NOT_MATCH_ERROR = "Указанная кодировка не соответствует полю \"%s\" в файле";

    String UTF8_CODE = "UTF-8";
    String WINDOWS_CODE = "Windows-1251";
    String DOS_CODE = "Cp866";

    /**
     * Возвращает код кодировки на основе удобочитаемого наименования кодировки
     *
     * @param displayName наименование кодировки
     * @return код кодировки
     */
    @NotNull String getCode(String displayName);

    /**
     * Сранивает кодировку указанную пользователем и кодировку найденную в файле,
     * бросает исключение в случае ошибки
     *
     * @param encoding          кодировка указанная пользователем на фронте
     * @param encodingFromFile  кодировка указанная в файле
     * @param encodingFieldName название поля с кодировкой (используется в исключении)
     */
    void compareEncodings(String encoding, String encodingFromFile, String encodingFieldName);
}
