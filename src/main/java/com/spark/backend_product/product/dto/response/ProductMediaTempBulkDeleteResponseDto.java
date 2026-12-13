package com.spark.backend_product.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductMediaTempBulkDeleteResponseDto {

    @Schema(description = "soft delete된 임시 미디어 개수")
    private int deletedCount;

    @Schema(description = "soft delete된 임시 미디어 UUID 목록")
    private List<String> mediaUuids;

    public static ProductMediaTempBulkDeleteResponseDto of(List<String> mediaUuids) {
        return ProductMediaTempBulkDeleteResponseDto.builder()
                .deletedCount(mediaUuids.size())
                .mediaUuids(mediaUuids)
                .build();
    }

}
