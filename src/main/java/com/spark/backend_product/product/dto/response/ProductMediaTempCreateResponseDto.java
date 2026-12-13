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
public class ProductMediaTempCreateResponseDto {

    @Schema(description = "임시 미디어 UUID")
    private String mediaUuid;

    @Schema(description = "미디어 접근 URL")
    private String mediaUrl;

    @Schema(description = "미디어 파일 유형", example = "IMAGE")
    private String fileType;

    @Schema(description = "S3 object key")
    private String fileName;

    public static ProductMediaTempCreateResponseDto of(
            String mediaUuid,
            String mediaUrl,
            String fileType,
            String fileName) {
        return ProductMediaTempCreateResponseDto.builder()
                .mediaUuid(mediaUuid)
                .mediaUrl(mediaUrl)
                .fileType(fileType)
                .fileName(fileName)
                .build();
    }

}
