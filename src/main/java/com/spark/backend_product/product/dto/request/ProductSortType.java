package com.spark.backend_product.product.dto.request;

import java.util.Arrays;
import java.util.Optional;

public enum ProductSortType {

    LATEST,
    POPULAR,
    PRICE_ASC,
    PRICE_DESC;

    public static Optional<ProductSortType> find(String value) {
        return Arrays.stream(values())
                .filter((sortType) -> sortType.name().equalsIgnoreCase(value))
                .findFirst();
    }

}
