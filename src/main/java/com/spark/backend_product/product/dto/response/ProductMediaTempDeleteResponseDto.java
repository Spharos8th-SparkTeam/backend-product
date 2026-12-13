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
public class ProductMediaTempDeleteResponseDto {

    @Schema(description = "soft delete된 임시 미디어 UUID")
    private String mediaUuid;

    public static ProductMediaTempDeleteResponseDto of(String mediaUuid) {
        return ProductMediaTempDeleteResponseDto.builder()
                .mediaUuid(mediaUuid)
                .build();
    }

}
