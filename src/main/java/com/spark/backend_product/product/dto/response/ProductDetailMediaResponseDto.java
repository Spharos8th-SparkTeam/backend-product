package com.spark.backend_product.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProductDetailMediaResponseDto {

    @Schema(description = "미디어 파일명")
    private String fileName;

    @Schema(description = "미디어 정렬 순서")
    private Integer sortOrder;

}
