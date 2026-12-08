package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductUserPageResponseDto;
import com.spark.backend_product.product.service.ProductUserPageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product User", description = "상품 유저 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductUserPageController {

    private final ProductUserPageService productUserPageService;

    @Operation(summary = "유저 판매중 상품 조회",
            description = "userUuid에 해당하는 유저가 등록한 상품 중 판매 상태가 판매중인 상품을 최신 등록순으로 25개(5x5)씩 조회하는 커서 기반 무한 스크롤 API이다. 첫 요청은 cursor 없이 호출하고, 이후에는 응답의 nextCursor를 cursor로 전달해 다음 25개를 조회한다. hasNext가 false이면 더 이상 조회할 상품이 없다. 존재하지 않는 cursor는 400을 반환한다. 썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다.")
    @GetMapping("/{userUuid}/sell")
    public ResponseEntity<ProductUserPageResponseDto> getUserSellingProducts(
            @Parameter(description = "조회할 유저 UUID", example = "a304f8d0-eb2a-11f1-984c-b687d306fb7b")
            @PathVariable String userUuid,
            @Parameter(description = "이전 응답의 nextCursor. 생략하면 첫 25개를 조회한다", example = "dddddddd-0000-4000-a000-000000000060")
            @RequestParam(required = false) String cursor) {
        return ResponseEntity.ok(productUserPageService.getUserSellingProducts(userUuid, cursor));
    }

    @Operation(summary = "유저 판매완료 상품 조회",
            description = "userUuid에 해당하는 유저가 등록한 상품 중 판매 상태가 판매완료인 상품을 최신 등록순으로 25개(5x5)씩 조회하는 커서 기반 무한 스크롤 API이다. 첫 요청은 cursor 없이 호출하고, 이후에는 응답의 nextCursor를 cursor로 전달해 다음 25개를 조회한다. hasNext가 false이면 더 이상 조회할 상품이 없다. 존재하지 않는 cursor는 400을 반환한다. 썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다.")
    @GetMapping("/{userUuid}/sold")
    public ResponseEntity<ProductUserPageResponseDto> getUserSoldProducts(
            @Parameter(description = "조회할 유저 UUID", example = "a304f8d0-eb2a-11f1-984c-b687d306fb7b")
            @PathVariable String userUuid,
            @Parameter(description = "이전 응답의 nextCursor. 생략하면 첫 25개를 조회한다", example = "dddddddd-0000-4000-a000-000000000055")
            @RequestParam(required = false) String cursor) {
        return ResponseEntity.ok(productUserPageService.getUserSoldProducts(userUuid, cursor));
    }

}
