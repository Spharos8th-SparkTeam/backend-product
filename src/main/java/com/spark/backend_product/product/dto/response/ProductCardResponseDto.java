package com.spark.backend_product.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ProductCardResponseDto {

    private String productUuid;
    private String thumbnailFileName;
    private String title;
    private BigDecimal price;
    private String status;
    private Long wishCount;
    private String categoryName;

}
