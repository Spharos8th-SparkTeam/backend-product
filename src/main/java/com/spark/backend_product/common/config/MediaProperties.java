package com.spark.backend_product.common.config;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class MediaProperties {

    // 로컬 기본값. 운영에서는 MEDIA_BASE_URL 환경변수로 S3/CDN 공개 베이스 URL을 주입한다
    private static final String LOCAL_MEDIA_BASE_URL = "http://localhost:9000";

    private final String mediaBaseUrl;

    public MediaProperties(Environment environment) {
        String configured = environment.getProperty("MEDIA_BASE_URL", LOCAL_MEDIA_BASE_URL);
        this.mediaBaseUrl = trimTrailingSlash(configured.trim());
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
