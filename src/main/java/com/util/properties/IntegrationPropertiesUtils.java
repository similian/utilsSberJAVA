package com.sb.cm.ufs.cash.util.properties;

import com.sb.cm.ufs.cash.exception.SbertCashRuntimeException;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

public class IntegrationPropertiesUtils {

    protected static IntegrationClientProperties mergeWithClientProfileProperties(IntegrationClientProperties properties, Map<String, ? extends IntegrationClientProperties> profilesProperties) {
        if (properties == null || StringUtils.isEmpty(properties.getProfile())) {
            return null;
        }
        IntegrationClientProperties profileProperties;
        if (profilesProperties == null || (profileProperties = profilesProperties.get(properties.getProfile())) == null) {
            throw new SbertCashRuntimeException("not defined profile " + properties.getProfile());
        }
        properties.setTimeout(ObjectUtils.defaultIfNull(properties.getTimeout(), profileProperties.getTimeout()));
        properties.setRetries(ObjectUtils.defaultIfNull(properties.getRetries(), profileProperties.getRetries()));
        return profileProperties;
    }

    protected static IntegrationHTTPClientProperties mergeWithHTTPClientProfileProperties(IntegrationHTTPClientProperties properties, Map<String, ? extends IntegrationHTTPClientProperties> profilesProperties) {
        IntegrationHTTPClientProperties profileProperties = (IntegrationHTTPClientProperties) mergeWithClientProfileProperties(properties, profilesProperties);
        if (profileProperties != null) {
            properties.setUrl(ObjectUtils.defaultIfNull(properties.getUrl(), profileProperties.getUrl()));
            properties.setConnectTimeout(ObjectUtils.defaultIfNull(properties.getConnectTimeout(), profileProperties.getConnectTimeout()));
        }
        return profileProperties;
    }


}