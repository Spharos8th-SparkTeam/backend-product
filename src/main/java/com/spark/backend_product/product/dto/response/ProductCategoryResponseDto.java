package com.spark.backend_product.product.dto.response;

import com.spark.backend_product.product.entity.ProductCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductCategoryResponseDto {

    private String categoryUuid;
    private String name;

    public static ProductCategoryResponseDto from(ProductCategory productCategory) {
        return ProductCategoryResponseDto.builder()
                .categoryUuid(productCategory.getCategoryUuid())
                .name(productCategory.getName())
                .build();
    }
    
}
