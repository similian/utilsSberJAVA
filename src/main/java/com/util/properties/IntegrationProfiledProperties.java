package com.sb.cm.ufs.cash.util.properties;

import lombok.Data;

@Data
public abstract class IntegrationProfiledProperties {

    /**
     * Профиль параметров, для определения конфига по умолчанию
     */
    private String profile;
}
