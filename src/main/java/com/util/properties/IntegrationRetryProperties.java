package com.sb.cm.ufs.cash.util.properties;

import com.sb.cm.ufs.cash.exception.SbertCashRetryableException;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class IntegrationRetryProperties {

    /**
     * Количество повторных вызовов
     */
    @NotNull
    private Integer attempts;

    /**
     * Дефолтный конфиг для определения задержки перед повторным вызовом.
     */
    private IntegrationRetryBackoffProperties backoff;

    /**
     * Профилированный конфиг, используемый в случае получения {@link SbertCashRetryableException}.
     * При этом берется профиль соответсвующий значению {@link SbertCashRetryableException#getId()}
     */
    private Map<String, IntegrationRetryBackoffProperties> backoffs;
}
