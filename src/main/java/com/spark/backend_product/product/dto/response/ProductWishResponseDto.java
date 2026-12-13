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
public class ProductWishResponseDto {

    @Schema(description = "상품 UUID")
    private String productUuid;

    @Schema(description = "현재 회원의 찜 여부 (등록 후 true, 취소 후 false)")
    private boolean wished;

    @Schema(description = "변경 후 상품 찜 수")
    private Long wishCount;

    public static ProductWishResponseDto of(String productUuid, boolean wished, Long wishCount) {
        return ProductWishResponseDto.builder()
                .productUuid(productUuid)
                .wished(wished)
                .wishCount(wishCount)
                .build();
    }

}
