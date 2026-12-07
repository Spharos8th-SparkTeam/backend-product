package com.spark.backend_product.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MediaProperties {

    private final String mediaBaseUrl;

    public MediaProperties(@Value("${media.base-url}") String mediaBaseUrl) {
        this.mediaBaseUrl = trimTrailingSlash(mediaBaseUrl.trim());
    }

    public String buildMediaUrl(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return mediaBaseUrl;
        }
        if (fileName.startsWith("http://") || fileName.startsWith("https://")) {
            return fileName;
        }
        if (fileName.startsWith("/")) {
            return mediaBaseUrl + fileName;
        }
        return mediaBaseUrl + "/" + fileName;
    }

    private String trimTrailingSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
