package com.spark.backend_product.product.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductCardPageResponseDto {

    private List<ProductCardResponseDto> content;

    @Schema(description = "현재 페이지 번호 (1부터 시작)")
    private int page;

    @Schema(description = "페이지당 상품 수")
    private int size;

    @Schema(description = "전체 상품 수")
    private long totalElements;

    @Schema(description = "전체 페이지 수")
    private int totalPages;

    public static ProductCardPageResponseDto from(Page<ProductCardResponseDto> productCardPage) {
        return ProductCardPageResponseDto.builder()
                .content(productCardPage.getContent())
                .page(productCardPage.getNumber() + 1)
                .size(productCardPage.getSize())
                .totalElements(productCardPage.getTotalElements())
                .totalPages(productCardPage.getTotalPages())
                .build();
    }

}
