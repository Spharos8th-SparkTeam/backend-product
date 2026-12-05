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
public class ProductManageDeleteResponseDto {

    @Schema(description = "삭제된 상품 UUID")
    private String productUuid;

    public static ProductManageDeleteResponseDto of(String productUuid) {
        return ProductManageDeleteResponseDto.builder()
                .productUuid(productUuid)
                .build();
    }

}
