package com.spark.backend_product.product.dto.response;

import com.spark.backend_product.product.entity.custom.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ProductCardResponseDto {

    private String productUuid;

    @Schema(description = "썸네일 접근 URL (MEDIA_BASE_URL + fileName)")
    private String mediaUrl;

    @Schema(description = "S3 object key")
    private String fileName;

    @Schema(description = "파일 크기(byte)", example = "204800")
    private Long fileSize;

    @Schema(description = "미디어 파일 유형", example = "IMAGE")
    private String fileType;

    private String title;
    private BigDecimal price;
    private Status status;
    private Long wishCount;
    private String categoryName;

}
