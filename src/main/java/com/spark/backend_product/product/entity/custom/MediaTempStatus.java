package com.spark.backend_product.product.entity.custom;

import lombok.Getter;

@Getter
public enum MediaTempStatus {

    TEMP("임시 저장"),
    CONFIRMED("확정");

    private final String description;

    MediaTempStatus(String description) {
        this.description = description;
    }
}
