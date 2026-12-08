package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.service.ProductSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Search", description = "상품 검색 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductSearchController {

    private final ProductSearchService productSearchService;

    @Operation(summary = "검색 상품 목록 조회",
            description = "상품명 기준으로 검색한 상품을 페이지당 25개씩 조회한다. 검색어는 필수이며 공백을 제외하고 1자 이상 50자 이하여야 한다. 검색어를 공백 기준으로 나눠 모든 키워드가 상품명에 포함된 상품만 조회한다. 정렬은 최신순(기본값), 인기순(찜 수, 같으면 조회수), 낮은 가격순, 높은 가격순 중 선택한다. 1차 카테고리 UUID를 선택하면 해당 카테고리의 상품만 조회하며, 1차 카테고리가 아니거나 존재하지 않는 UUID는 404를 반환한다. 국가, 판매 상태, 가격대 필터는 전체 상품 목록 조회와 동일하다. 범위를 벗어난 페이지는 빈 목록을 반환한다. 썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다.")
    @GetMapping
    public ResponseEntity<ProductCardPageResponseDto> searchProducts(
            @Parameter(description = "검색어 (공백 기준으로 분리하며 모든 키워드가 포함된 상품만 조회, 1~50자)", example = "미개봉")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "페이지 번호 (1부터 시작)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "정렬 방식 (latest: 최신순, popular: 인기순, price_asc: 낮은 가격순, price_desc: 높은 가격순)",
                    schema = @Schema(allowableValues = {"latest", "popular", "price_asc", "price_desc"},
                            defaultValue = "latest"))
            @RequestParam(defaultValue = "latest") String sort,
            @Parameter(description = "1차 카테고리(물품 종류) UUID 필터. 생략하면 전체 카테고리", example = "f094bdb7-eb3a-11f1-984c-b687d306fb7b")
            @RequestParam(required = false) String categoryUuid,
            @Parameter(description = "국가 필터 (일본, 중국, 대만, 미국, 덴마크, 체코, 독일 중 하나). 생략하면 전체 국가", example = "일본")
            @RequestParam(required = false) String country,
            @Parameter(description = "판매 상태 필터 (all: 전체, on_sale: 판매중, reserved: 예약중, sold: 판매완료)",
                    schema = @Schema(allowableValues = {"all", "on_sale", "reserved", "sold"},
                            defaultValue = "all"))
            @RequestParam(defaultValue = "all") String status,
            @Parameter(description = "최저가 (달러, 0 이상). 이 가격 이상인 상품만 조회한다. 생략하면 하한 없음", example = "10")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "최고가 (달러, 0 이상, 최저가 이상). 이 가격 이하인 상품만 조회한다. 생략하면 상한 없음", example = "100")
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(productSearchService.searchProducts(
                keyword, page, sort, categoryUuid, country, status, minPrice, maxPrice));
    }

}
