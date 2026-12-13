package com.spark.backend_product.product.dto.response;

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
public class ProductManageCreateResponseDto {

    @Schema(description = "등록된 상품 UUID")
    private String productUuid;

    public static ProductManageCreateResponseDto of(String productUuid) {
        return ProductManageCreateResponseDto.builder()
                .productUuid(productUuid)
                .build();
    }

}
