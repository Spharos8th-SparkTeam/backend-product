package com.spark.backend_product.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

// JPQL 생성자 표현식에서 직접 생성하므로 public 생성자가 필요
@Getter
@AllArgsConstructor
public class ProductCardResponseDto {

    private String productUuid;
    private String thumbnailFileName;
    private String title;
    private BigDecimal price;
    private String status;

}
