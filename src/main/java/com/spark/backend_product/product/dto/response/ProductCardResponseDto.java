package com.spark.backend_product.product.dto.response;

import com.spark.backend_product.product.entity.custom.Status;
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
    private Status status;
    private Long wishCount;
    private String categoryName;

}
