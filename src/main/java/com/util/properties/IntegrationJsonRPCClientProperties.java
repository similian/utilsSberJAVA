package com.sb.cm.ufs.cash.util.properties;

import lombok.Data;

@Data
public class IntegrationJsonRPCClientProperties extends IntegrationHTTPClientProperties {

    /**
     * Эндпоинт сервиса
     */
    private String path;

}
