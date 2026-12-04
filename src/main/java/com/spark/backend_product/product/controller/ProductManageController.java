package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.service.ProductManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@Tag(name = "Product", description = "상품 API")
@Controller
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductManageController {

    private final ProductManageService productManageService;

    // [현재 임시 처리 방식] 인증 미적용으로 /products/{userUuid} 경로에서 판매자를 식별한다
    // [향후 변경 계획] 인증 적용 후 POST /products 로 변경하고 인증 주체로 판매자를 식별한다
    @Operation(summary = "상품 등록",
            description = "판매 등록 페이지의 상품 정보 등록 API이다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태를 받아 "
                    + "product/product_list/product_count/product_media를 단일 트랜잭션으로 생성한다. "
                    + "delivery_fee_included는 요청으로 받지 않으며 기본값 false(0)로 저장한다. "
                    + "이미지는 요청으로 받지 않으며 thumbnailed=1 더미 미디어 1건을 자동 생성한다. "
                    + "인증 적용 전까지 userUuid는 경로 변수로 전달한다.")
    @PostMapping("/{userUuid}")
    @ResponseBody
    @ResponseStatus(HttpStatus.CREATED)
    public ProductManageCreateResponseDto createProduct(
            @Parameter(description = "판매자 유저 UUID (임시 인증 대체)",
                    example = "a304f8d0-eb2a-11f1-984c-b687d306fb7b")
            @PathVariable String userUuid,
            @RequestBody ProductManageCreateRequestDto request) {
        return productManageService.createProduct(userUuid, request);
    }

}
