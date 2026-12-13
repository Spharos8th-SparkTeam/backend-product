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
public class ProductManageUpdateResponseDto {

    @Schema(description = "수정된 상품 UUID")
    private String productUuid;

    public static ProductManageUpdateResponseDto of(String productUuid) {
        return ProductManageUpdateResponseDto.builder()
                .productUuid(productUuid)
                .build();
    }

}
