package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductDetailResponseDto;
import com.spark.backend_product.product.service.ProductDetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Detail", description = "상품 상세 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductDetailController {

    private final ProductDetailService productDetailService;

    @Operation(summary = "판매 상품 상세 조회",
            description = "productUuid에 해당하는 상품의 상세 정보를 조회한다. 상품 사진/동영상 목록, 상품명, 가격(달러), 상세 설명, "
                    + "조회수, 찜 수, 상품 상태, 1차 카테고리(물품 종류), 2차 카테고리(국가), 등록 날짜, 판매자 UUID를 반환한다. "
                    + "medias는 mediaUrl(MEDIA_BASE_URL+fileName), fileType, fileName(S3 key), fileSize, sortOrder를 포함한다. "
                    + "조회 성공 시 product_count의 view_count를 1 증가시키며, 응답 조회수는 증가된 값을 반환한다. "
                    + "존재하지 않거나 삭제된 상품은 404를 반환하며 조회수를 증가시키지 않는다. "
                    + "판매자 UUID 외의 판매자 정보는 포함하지 않는다.")
    @GetMapping("/{productUuid}")
    public ResponseEntity<ProductDetailResponseDto> getProductDetail(
            @Parameter(description = "조회할 상품 UUID", example = "dddddddd-0000-4000-a000-000000000001")
            @PathVariable String productUuid) {
        ProductDetailResponseDto response = productDetailService.getProductDetail(productUuid);
        return ResponseEntity.ok(response);
    }

}
