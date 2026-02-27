package com.sb.cm.ufs.cash.util;

import com.sb.cm.ufs.cash.enums.masking.Masking;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MaskUtils {

    public static boolean isMaskingDisabled = false; // может быть перезаписано в LoggerSettingsFilter

    private MaskUtils() {
    }

    public static Object maskValue(Object value, Masking masking) {
        if (isMaskingDisabled) return value;

        if (masking != null && value instanceof String) {
            if (Masking.LOGIN == masking) {
                return maskLogin((String) value);
            } else if (Masking.DOCUMENT_SERIES_NUMBER == masking) {
                return maskDocumentSeriesNumber((String) value);
            } else if (Masking.ACCOUNT_NUMBER == masking) {
                return maskAccountNumber((String) value);
            } else if (Masking.CODE == masking) {
                return Masking.CODE.getReplaceChar();
            } else if (Masking.MASK_EMAIL == masking) {
                return maskEmail((String) value);
            } else if (Masking.FIO == masking) {
                return maskFIO((String) value);
            } else if (Masking.ADDRESS_LINE == masking) {
                return maskAddress((String) value);
            } else if (Masking.DOCUMENT_ISSUE_WHO == masking) {
                return maskDocumentWho((String) value);
            } else {
                return ((String) value).replaceAll(masking.getRegex(), masking.getReplaceChar());
            }
        }
        if (masking != null && value instanceof Integer) {
            return (value.toString()).replaceAll(masking.getRegex(), masking.getReplaceChar());
        }
        if (masking != null && value instanceof Double) {
            return (value.toString()).replaceAll(masking.getRegex(), masking.getReplaceChar());
        }
        if (masking != null && value instanceof Long) {
            if (Masking.DOCUMENT_ISSUE_DATE_YYYYMMDD == masking) {
                return maskDocumentIssueDateyyymmdd((Long) value);
            }
            if (Masking.DOCUMENT_ISSUE_DATE_DDMMYYYY == masking) {
                return maskDocumentIssueDateddmmyyyy((Long) value);
            }
            return (value.toString()).replaceAll(masking.getRegex(), masking.getReplaceChar());
        }
        return value;
    }

    private static Object maskEmail(String value) {
        if (StringUtils.isNotEmpty(value)) {
            var stringBuilder = new StringBuilder(value);
            stringBuilder.replace(4, stringBuilder.length(), "*".repeat(stringBuilder.length() - 4));
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber != null) {
            var result = new StringBuilder();
            var count = 0;
            for (char ch : phoneNumber.toCharArray()) {
                if (Character.isDigit(ch)) {
                    if (count > 3 && count < 9) {
                        result.append("*");
                    } else {
                        result.append(ch);
                    }
                    count++;
                } else {
                    result.append(ch);
                }
            }
            return result.toString();
        } else {
            return null;
        }
    }

    private static String maskLogin(String login) {
        if (StringUtils.isNotEmpty(login)) {
            var stringBuilder = new StringBuilder(login);
            if (login.length() <= 4) {
                stringBuilder.replace(1, login.length(), "*".repeat(3));
            } else {
                stringBuilder.replace(2, stringBuilder.length() - 2, "*".repeat(4));
            }
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskAddress(String address) {
        if (StringUtils.isNotEmpty(address)) {
            Pattern pattern = Pattern.compile("^(.* )(.+?)$");
            Matcher matcher = pattern.matcher(address);

            if (matcher.matches()) {
                return matcher.group(1) + "***";
            }
            return "***";
        } else {
            return null;
        }
    }

    private static String maskDocumentWho(String docWho) {
        if (StringUtils.isNotBlank(docWho)) {

            Pattern patternSimple = Pattern.compile("(.*ФМС)|(.*ВД)|(МИГРАЦ.*)|(ПУНКТ)|(ОТДЕЛ.*)|(ФЕД.*)|(РОС.*)|(ТП)|(№)|(ПО)|(ВОПРОСАМ)|(ОМ)");
            Pattern patternAria = Pattern.compile("(ОБЛ.*)");
            Pattern patternCity = Pattern.compile("(ГОР.*)|(Г.?)|(ОКР.*)");

            String[] result = docWho.split(" ");

            for (int i = 0; i < result.length; i++) {

                Matcher matcher = patternSimple.matcher(result[i].toUpperCase());
                if (matcher.matches()) {
                    continue;
                }

                if (i + 2 < result.length) {
                    matcher = patternAria.matcher(result[i + 1].toUpperCase());
                    if (matcher.matches()) {
                        i++;
                        continue;
                    }

                    matcher = patternCity.matcher(result[i].toUpperCase());
                    if (matcher.matches()) {
                        i++;
                        continue;
                    }
                }
                result[i] = "*";
            }

            return String.join(" ", result);
        } else {
            return "";
        }
    }

    /*   private static String maskStreet(String street, String replaceChar) {
           if (StringUtils.isNotEmpty(street)) {
               String[] arr = street.split(StringUtils.SPACE);
               StringBuilder result = new StringBuilder();
               for (String word : arr) {
                   if (StringUtils.isNotBlank(result)) {
                       result.append(StringUtils.SPACE);
                   }
                   if (word.length() <= 4) {
                       result.append(replaceChar.repeat(word.length()));
                   } else {
                       result.append(replaceChar.repeat(4))
                               .append(word.substring(4));
                   }
               }
               return result.toString();
           } else {
               return street;
           }
       }
   */
    private static String maskDocumentSeriesNumber(String documentSeriesNumber) {
        if (StringUtils.isNotEmpty(documentSeriesNumber) && documentSeriesNumber.length() >= 6) {
            var stringBuilder = new StringBuilder(documentSeriesNumber);
            stringBuilder.replace(0, 2, "*".repeat(2));
            stringBuilder.replace(documentSeriesNumber.length() - 6, documentSeriesNumber.length() - 2, "*".repeat(4));
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskDocumentIssueDateyyymmdd(Long documentIssueDate) {
        Date date = new Date(documentIssueDate);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        String strDate = formatter.format(date);
        if (StringUtils.isNotEmpty(strDate) && strDate.length() >= 9) {
            var stringBuilder = new StringBuilder(strDate);
            stringBuilder.replace(3, 4, "*");
            stringBuilder.replace(6, 7, "*");
            stringBuilder.replace(9, 10, "*");
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskDocumentIssueDateddmmyyyy(Long documentIssueDate) {
        Date date = new Date(documentIssueDate);
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        String strDate = formatter.format(date);
        if (StringUtils.isNotEmpty(strDate) && strDate.length() >= 6) {
            var stringBuilder = new StringBuilder(strDate);
            stringBuilder.replace(1, 2, "*");
            stringBuilder.replace(4, 5, "*");
            stringBuilder.replace(9, 10, "*");
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskAccountNumber(String accountNumber) {
        if (StringUtils.isNotEmpty(accountNumber) && accountNumber.length() >= 20) {
            var stringBuilder = new StringBuilder(accountNumber);
            int repeat = accountNumber.length() - 12;
            stringBuilder.replace(8, accountNumber.length() - 4, "*".repeat(repeat));
            return stringBuilder.toString();
        } else {
            return null;
        }
    }

    private static String maskFIO(String fio) {
        if (StringUtils.isNotBlank(fio)) {
            String[] list = fio.split(StringUtils.SPACE);
            list[0] = list[0].charAt(0) + ".";
            return String.join(StringUtils.SPACE, list);
        } else {
            return fio;
        }
    }
}
