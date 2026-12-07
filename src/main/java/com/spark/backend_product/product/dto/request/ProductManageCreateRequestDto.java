package com.spark.backend_product.product.dto.request;

import com.spark.backend_product.product.entity.custom.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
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
public class ProductManageCreateRequestDto {

    @Schema(description = "상품명", example = "MG RX-78-2 건담")
    private String title;

    @Schema(description = "상품 설명 (최소 10자)", example = "미개봉 신품입니다. 박스 포함 상태 좋습니다.")
    private String description;

    @Schema(description = "상품 가격 (달러, 0 ~ 1000000)", example = "45.00")
    private BigDecimal price;

    @Schema(description = "2차 카테고리 UUID (국가). product_list에 저장된다",
            example = "cccccccc-0000-4000-a000-000000000301")
    private String categoryUuid;

    @Schema(description = "판매 상태. 생략 시 ON_SALE(판매중)", example = "ON_SALE",
            allowableValues = {"ON_SALE", "RESERVED", "SOLD"})
    private Status status;

    @Schema(description = "TEMP 미디어 UUID 목록. 순서가 sortOrder가 되며 첫 항목이 대표 이미지다",
            example = "[\"11111111-1111-4111-a111-111111111111\"]")
    private List<String> mediaUuids;

}
