package com.spark.backend_product.product.controller;

import com.spark.backend_product.product.dto.response.ProductCategoryResponseDto;
import com.spark.backend_product.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Tag(name = "Product", description = "상품 API")
@Controller
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "최상위 물품 카테고리 목록 조회",
            description = "depth가 1인 최상위 카테고리만 조회하며 하위 카테고리는 포함하지 않는다.")
    @GetMapping("/categories")
    @ResponseBody
    public List<ProductCategoryResponseDto> getTopProductCategories() {
        return productService.getTopProductCategories();
    }
    
}
