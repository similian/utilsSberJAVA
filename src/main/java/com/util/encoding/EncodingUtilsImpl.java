package com.sb.cm.ufs.cash.util.encoding;

import com.sb.cm.cash.domain.exception.parser.ParserException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Утилитарный сервис для работы с кодировками
 */
@Service
public class EncodingUtilsImpl implements EncodingUtils {

    @SuppressWarnings("java:S1192")
    private static final Map<String, String> ENCODINGS_MAPPING = Map.of(
            "UTF8", UTF8_CODE,
            "WINDOWS", WINDOWS_CODE,
            "DOS", DOS_CODE,
            UTF8_CODE, UTF8_CODE,
            "WINDOWS-1251", WINDOWS_CODE,
            "CP866", DOS_CODE
    );

    @Override
    @NotNull
    public String getCode(String displayName) {
        if (StringUtils.isEmpty(displayName)) {
            return UTF8_CODE;
        }
        return Optional.ofNullable(ENCODINGS_MAPPING.get(displayName.toUpperCase(Locale.ROOT)))
                .orElseThrow(() -> new ParserException(UNSUPPORTED_ENCODING_ERROR + displayName));
    }

    @Override
    public void compareEncodings(String encoding, String encodingFromFile, String encodingFieldName) {
        if (StringUtils.isBlank(encodingFromFile)) {
            throw new ParserException(String.format(MISSING_ENCODING_FIELD_ERROR_PATTERN, encodingFieldName));
        }
        if (!getCode(encodingFromFile).equals(encoding)) {
            throw new ParserException(String.format(ENCODING_DOES_NOT_MATCH_ERROR, encodingFieldName));
        }
    }
}
