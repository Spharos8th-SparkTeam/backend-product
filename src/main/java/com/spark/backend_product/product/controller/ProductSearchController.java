package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.service.ProductSearchService;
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
public class ProductSearchController {

    private final ProductSearchService productSearchService;

    @Operation(summary = "검색 상품 목록 조회",
            description = "상품명 기준으로 검색한 상품을 최신순으로 페이지당 25개씩 조회한다. 검색어는 필수이며 공백을 제외하고 1자 이상 50자 이하여야 한다. 검색어를 공백 기준으로 나눠 키워드 중 하나라도 상품명에 포함된 상품을 조회한다. 범위를 벗어난 페이지는 빈 목록을 반환한다.")
    @GetMapping
    @ResponseBody
    public ProductCardPageResponseDto searchProducts(
            @Parameter(description = "검색어 (공백 기준으로 분리하며 키워드 중 하나라도 포함된 상품 조회, 1~50자)", example = "미개봉")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page) {
        return productSearchService.searchProducts(keyword, page);
    }

}
