package com.spark.backend_product.product.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
public class ProductMediaTempCreateRequestDto {

    @Schema(description = "미디어 파일 유형", example = "IMAGE", allowableValues = {"IMAGE", "VIDEO"})
    private String fileType;

    @Schema(description = "S3 object key", example = "/products/temp/uuid-sample.jpg")
    private String fileName;

    @Schema(description = "파일 크기(byte)", example = "204800")
    private Long fileSize;

}
