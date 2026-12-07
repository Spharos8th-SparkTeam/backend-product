package com.spark.backend_product.product.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProductDetailMediaQueryDto {

    private String fileType;
    private String fileName;
    private Long fileSize;
    private Integer sortOrder;

}
