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
public class ProductUserPageResponseDto {

    private List<ProductCardResponseDto> content;

    @Schema(description = "요청한 상품 수 (고정 25)")
    private int size;

    @Schema(description = "다음 상품 존재 여부")
    private boolean hasNext;

    @Schema(description = "다음 요청에 전달할 커서. 다음 상품이 없으면 null")
    private String nextCursor;

    public static ProductUserPageResponseDto of(
            List<ProductCardResponseDto> content, int size, boolean hasNext) {
        String nextCursor = hasNext ? content.get(content.size() - 1).getProductUuid() : null;

        return ProductUserPageResponseDto.builder()
                .content(content)
                .size(size)
                .hasNext(hasNext)
                .nextCursor(nextCursor)
                .build();
    }

}
