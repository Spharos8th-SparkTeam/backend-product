package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.dto.response.ProductCategoryResponseDto;
import com.spark.backend_product.product.service.ProductMainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Main", description = "상품 메인페이지 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductMainController {

    private final ProductMainService productMainService;

    @Operation(summary = "최상위 물품 카테고리 목록 조회",
            description = "depth가 1인 최상위 카테고리만 조회하며 하위 카테고리는 포함하지 않는다.")
    @GetMapping("/categories")
    public ResponseEntity<List<ProductCategoryResponseDto>> getTopProductCategories() {
        return ResponseEntity.ok(productMainService.getTopProductCategories());
    }

    @Operation(summary = "메인페이지 신상품 목록 조회",
            description = "판매완료를 제외한 등록일 기준 최신 상품 25개 중 랜덤 5개를 조회한다. "
                    + "상품이 부족하면 있는 만큼만 반환한다. "
                    + "썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다.")
    @GetMapping("/main/new")
    public ResponseEntity<List<ProductCardResponseDto>> getMainNewProducts() {
        return ResponseEntity.ok(productMainService.getMainNewProducts());
    }

    @Operation(summary = "메인페이지 인기 상품 목록 조회",
            description = "판매완료를 제외한 인기순(찜 수, 같으면 조회수) 상위 25개 중 랜덤 5개를 조회한다. "
                    + "상품이 부족하면 있는 만큼만 반환한다. "
                    + "썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다.")
    @GetMapping("/main/popular")
    public ResponseEntity<List<ProductCardResponseDto>> getMainPopularProducts() {
        return ResponseEntity.ok(productMainService.getMainPopularProducts());
    }

}
