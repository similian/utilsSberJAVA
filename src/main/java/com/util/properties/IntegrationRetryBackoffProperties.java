package com.sb.cm.ufs.cash.util.properties;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class IntegrationRetryBackoffProperties {

    private final IntegrationRetryBackoffType type;

    @NotNull
    private final String value;

    public enum IntegrationRetryBackoffType {
        FIXED,
        EXPONENT
    }
}
