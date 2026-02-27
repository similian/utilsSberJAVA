package com.sb.cm.ufs.cash.util.properties;

import lombok.Data;

import javax.validation.Valid;

@Data
public abstract class IntegrationClientProperties extends IntegrationProfiledProperties {

    /**
     * Таймаут чтения, мс
     */
    private Long timeout;

    /**
     * Политика повторных вызовов
     */
    @Valid
    private IntegrationRetryProperties retries;
}