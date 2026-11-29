package com.spark.backend_product.product.entity.custom;

import lombok.Getter;

@Getter
public enum Status {

    ON_SALE("판매중"),
    RESERVED("예약중"),
    SOLD("판매완료");

    private final String description;

    Status(String description) {
        this.description = description;
    }
}
