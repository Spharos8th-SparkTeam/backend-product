package com.spark.backend_product.product.dto.response;

import com.spark.backend_product.product.entity.custom.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
public class ProductDetailResponseDto {

    private String productUuid;

    @Schema(description = "상품 사진/동영상 목록 (sortOrder 오름차순)")
    private List<ProductDetailMediaResponseDto> medias;

    private String title;

    @Schema(description = "상품 가격 (달러)")
    private BigDecimal price;

    private String description;

    private Long viewCount;

    private Long wishCount;

    private Status status;

    @Schema(description = "1차 카테고리 (물품 종류, 예: 레고)")
    private String topCategoryName;

    @Schema(description = "2차 카테고리 (국가, 예: 덴마크). 없으면 null")
    private String subCategoryName;

    private LocalDateTime createdAt;

    private String sellerUuid;

    public static ProductDetailResponseDto of(
            ProductDetailQueryDto queryDto,
            List<ProductDetailMediaResponseDto> medias,
            String topCategoryName,
            String subCategoryName,
            Long viewCount) {
        return ProductDetailResponseDto.builder()
                .productUuid(queryDto.getProductUuid())
                .medias(List.copyOf(medias))
                .title(queryDto.getTitle())
                .price(queryDto.getPrice())
                .description(queryDto.getDescription())
                .viewCount(viewCount)
                .wishCount(queryDto.getWishCount())
                .status(queryDto.getStatus())
                .topCategoryName(topCategoryName)
                .subCategoryName(subCategoryName)
                .createdAt(queryDto.getCreatedAt())
                .sellerUuid(queryDto.getSellerUuid())
                .build();
    }

}
