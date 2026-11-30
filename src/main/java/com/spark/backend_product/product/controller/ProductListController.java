package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.service.ProductListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Tag(name = "Product", description = "상품 API")
@Controller
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductListController {

    private final ProductListService productListService;

    @Operation(summary = "전체 상품 목록 조회",
            description = "전체 상품을 최신순(등록일 내림차순)으로 페이지당 25개씩 조회한다. 필터링은 적용하지 않으며 판매 상태와 관계없이 모두 포함한다. 범위를 벗어난 페이지는 빈 목록을 반환한다.")
    @GetMapping("/categories/all")
    @ResponseBody
    public ProductCardPageResponseDto getAllProducts(
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page) {
        return productListService.getAllProducts(page);
    }

}
