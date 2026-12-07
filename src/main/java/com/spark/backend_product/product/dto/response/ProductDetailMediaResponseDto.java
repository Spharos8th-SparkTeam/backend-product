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
public class ProductDetailMediaResponseDto {

    @Schema(description = "미디어 접근 URL")
    private String mediaUrl;

    @Schema(description = "미디어 파일 유형", example = "IMAGE")
    private String fileType;

    @Schema(description = "S3 object key")
    private String fileName;

    @Schema(description = "파일 크기(byte)", example = "204800")
    private Long fileSize;

    @Schema(description = "미디어 정렬 순서")
    private Integer sortOrder;

    public static ProductDetailMediaResponseDto of(
            String mediaUrl,
            String fileType,
            String fileName,
            Long fileSize,
            Integer sortOrder) {
        return ProductDetailMediaResponseDto.builder()
                .mediaUrl(mediaUrl)
                .fileType(fileType)
                .fileName(fileName)
                .fileSize(fileSize)
                .sortOrder(sortOrder)
                .build();
    }

}
