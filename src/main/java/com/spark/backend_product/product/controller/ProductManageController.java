package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.dto.response.ProductManageUpdateResponseDto;
import com.spark.backend_product.product.service.ProductManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Manage", description = "상품 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductManageController {

    private final ProductManageService productManageService;
    private final LoginMember loginMember;

    @Operation(summary = "상품 등록",
            description = "판매 등록 페이지의 상품 정보 등록 API이다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태를 받아 "
                    + "product/product_list/product_count/product_media를 단일 트랜잭션으로 생성한다. "
                    + "delivery_fee_included는 요청으로 받지 않으며 기본값 false(0)로 저장한다. "
                    + "이미지는 요청으로 받지 않으며 thumbnailed=1 더미 미디어 1건을 자동 생성한다. "
                    + "판매자는 X-Member-UUID 헤더로 전달하며, 게이트웨이가 서명한 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PostMapping
    public ResponseEntity<ProductManageCreateResponseDto> createProduct(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @RequestBody ProductManageCreateRequestDto request) {
        UUID sellerId = loginMember.requireMatching(memberId);
        ProductManageCreateResponseDto response = productManageService.createProduct(sellerId.toString(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "상품 수정",
            description = "판매 상품 관리의 판매 상품 수정 API이다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태를 받아 "
                    + "product/product_list/product_count/product_media를 단일 트랜잭션으로 수정한다. "
                    + "delivery_fee_included는 요청으로 받지 않으며 기본값 false(0)로 저장한다. "
                    + "이미지는 요청으로 받지 않으며 기존 product_media를 유지한다. "
                    + "판매완료(SOLD) 상태에서는 판매 상태만 변경할 수 있다. "
                    + "해당 상품의 판매자만 수정 가능하며, X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PutMapping("/{productUuid}")
    public ResponseEntity<ProductManageUpdateResponseDto> updateProduct(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @PathVariable String productUuid,
            @RequestBody ProductManageUpdateRequestDto request) {
        UUID sellerId = loginMember.requireMatching(memberId);
        ProductManageUpdateResponseDto response =
                productManageService.updateProduct(sellerId.toString(), productUuid, request);
        return ResponseEntity.ok(response);
    }

}
