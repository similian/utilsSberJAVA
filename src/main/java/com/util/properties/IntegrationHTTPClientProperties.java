package com.sb.cm.ufs.cash.util.properties;

import lombok.Data;

@Data
public class IntegrationHTTPClientProperties extends IntegrationClientProperties {

    /**
     * URL HTTP-сервиса
     */
    private String url;

    /**
     * Таймаут подключения, мс
     */
    private Long connectTimeout;
}
