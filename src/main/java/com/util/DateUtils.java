package com.sb.cm.ufs.cash.util;

import com.sb.cm.ufs.cash.exception.SbertCashRuntimeException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.FastDateFormat;
import org.springframework.stereotype.Component;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/**
 * Набор методов для работы с датой и временем
 */
@Component
public final class DateUtils {

    /**
     * Тайм-зона Москвы
     */
    public static final ZoneId MSK_TIMEZONE_ID = ZoneId.of("Europe/Moscow");

    /**
     * Строковый паттерн даты.
     */
    public static final String ISO_DATE_FORMATTER_STRING = "yyyy-MM-dd";
    /**
     * Строковый паттерн даты.
     */
    public static final String REPORT_DATE_FORMATTER_STRING = "dd.MM.yyyy";
    /**
     * Паттерн для преобразования даты операции.
     */
    public static final DateTimeFormatter REPORT_FORMATTER = DateTimeFormatter.ofPattern(REPORT_DATE_FORMATTER_STRING);
    /**
     * Строковый паттерн времени.
     */
    public static final String REPORT_TIME_FORMATTER_STRING = "HH:mm:ss";
    /**
     * Паттерн для преобразования даты исполнения документа.
     */
    public static final DateTimeFormatter REPORT_STATUS_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    /**
     * Начало текущего дня в часовом поясе MSK (00:00:00)
     */
    public static ZonedDateTime todayBegin() {
        return ZonedDateTime.now(MSK_TIMEZONE_ID).with(LocalTime.MIN);
    }

    /**
     * Конец текущего дня в часовом поясе MSK (23:59:59)
     */
    public static ZonedDateTime todayEnd() {
        return ZonedDateTime.now(MSK_TIMEZONE_ID).with(LocalTime.MAX);
    }

    /**
     * Формат данных для UI
     */
    public static final String JSON_DATE = "dd.MM.yyyy";

    /**
     * Формат данных для UI dateTime
     */
    public static final String JSON_DATE_TIME = "dd.MM.yyyy HH:mm";
    /**
     * Формат данных для UI
     */
    public static final String ISO_OFFSET_DATE_TIME_X = "yyyy-MM-dd'T'HH:mm:ss.SSSX";
    public static final String ISO_OFFSET_DATE_TIME_XXX = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";
    public static final String ISO_OFFSET_DATE_TIME_Z= "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    private DateUtils() {
    }

    /**
     * Возвращает текущее время в зоне МСК
     *
     * @return дата
     */
    public static ZonedDateTime getCurrentDate() {
        return ZonedDateTime.now(MSK_TIMEZONE_ID);
    }

    public static final String S_DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ssXXX";
    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(S_DATE_TIME_PATTERN).withZone(MSK_TIMEZONE_ID);

    /**
     * Преобразование строки в формат ZonedDateTime
     *
     * @param value строка
     * @return ZonedDateTime
     */
    public static ZonedDateTime getDate(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return ZonedDateTime.parse(value, DATE_TIME_FORMATTER);
    }

    /**
     * Форматирует дату в строку
     *
     * @param value дата
     * @return строка
     */
    public static String formatDate(ZonedDateTime value) {
        return value == null ? null : DATE_TIME_FORMATTER.format(value);
    }

    public static String formatJsonDateToString(Date date) {
        return formatDateToString(date, JSON_DATE);
    }
    public static String formatJsonDateToString(LocalDate date) {
        if (date == null) {
            return null;
        } else {
            return date.format(DateTimeFormatter.ofPattern(JSON_DATE));
        }
    }

    public static String formatOffsetDateTime2String4Dict(OffsetDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO_DATE_FORMATTER_STRING);
        return date.format(formatter);
    }

    public static String formatJsonDateTimeToString(LocalDateTime date) {
        if (date == null) {
            return null;
        } else {
            return date.format(DateTimeFormatter.ofPattern(ISO_OFFSET_DATE_TIME_Z));
        }
    }

    public static String formatDateToString(Date date, String dateFormat) {
        if (date == null) {
            return null;
        } else {
            FastDateFormat fastDateFormat = FastDateFormat.getInstance(dateFormat);
            return fastDateFormat.format(date);
        }
    }

    private static Date parse(String strDate, String format) {
        Date date = null;
        if (strDate != null && format != null) {
            DateFormat dateFormat = new SimpleDateFormat(format);
            try {
                date = dateFormat.parse(strDate);
            } catch (ParseException e) {
                throw new SbertCashRuntimeException("Error parsing data ", e);
            }
        }
        return date;
    }

    public static LocalDate parseJsonStringToLocalDate(String strDate, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return LocalDate.parse(strDate, formatter);
    }

    public static LocalDate parseJsonStringToLocalDate(String strDate) {
        return parseJsonStringToLocalDate(strDate, JSON_DATE);
    }

    public static LocalDate parseIsoOffsetStringToLocalDate(String strDate) {
        return LocalDate.parse(strDate, DateTimeFormatter.ofPattern(ISO_OFFSET_DATE_TIME_XXX));
    }

    public static LocalDateTime parseIsoOffsetStringToLocalDateTime(String strDate) {
        return LocalDateTime.parse(strDate, DateTimeFormatter.ofPattern(ISO_OFFSET_DATE_TIME_XXX));
    }


    public static Date parseJsonStringDate(String strDate) {
        return parse(strDate, JSON_DATE);
    }



    public static Date parseIsoOffsetStringDate(String strDate) {
        return parse(strDate, ISO_OFFSET_DATE_TIME_X);
    }

}
