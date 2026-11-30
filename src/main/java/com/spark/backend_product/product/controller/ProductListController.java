package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.service.ProductListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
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
            description = "전체 상품을 페이지당 25개씩 조회한다. 정렬은 최신순(기본값), 인기순(찜 수, 같으면 조회수), 낮은 가격순, 높은 가격순 중 선택한다. 국가를 선택하면 해당 국가의 상품만 조회한다. 판매 상태(전체 기본값, 판매중, 예약중, 판매완료)를 선택하면 해당 상태의 상품만 조회한다. 가격대 필터링은 적용하지 않는다. 범위를 벗어난 페이지는 빈 목록을 반환한다.")
    @GetMapping("/categories/all")
    @ResponseBody
    public ProductCardPageResponseDto getAllProducts(
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "정렬 방식 (latest: 최신순, popular: 인기순, price_asc: 낮은 가격순, price_desc: 높은 가격순)",
                    schema = @Schema(allowableValues = {"latest", "popular", "price_asc", "price_desc"},
                            defaultValue = "latest"))
            @RequestParam(defaultValue = "latest") String sort,
            @Parameter(description = "국가 필터 (일본, 중국, 대만, 미국, 덴마크, 체코, 독일 중 하나). 생략하면 전체 국가", example = "일본")
            @RequestParam(required = false) String country,
            @Parameter(description = "판매 상태 필터 (all: 전체, on_sale: 판매중, reserved: 예약중, sold: 판매완료)",
                    schema = @Schema(allowableValues = {"all", "on_sale", "reserved", "sold"},
                            defaultValue = "all"))
            @RequestParam(defaultValue = "all") String status) {
        return productListService.getAllProducts(page, sort, country, status);
    }

}
