package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductSearchRepository;
import com.spark.backend_product.product.validation.ProductListValidator;
import com.spark.backend_product.product.validation.ProductSearchValidator;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductSearchService {

    private static final int PRODUCT_SEARCH_PAGE_SIZE = 25;
    private static final String KEYWORD_DELIMITER_REGEX = "\\s+";

    private final ProductSearchRepository productSearchRepository;
    private final ProductSearchValidator productSearchValidator;
    private final ProductListValidator productListValidator;
    private final ProductFilterResolver productFilterResolver;
    private final ProductCardMediaMapper productCardMediaMapper;

    public ProductCardPageResponseDto searchProducts(
            String keyword, int page, String sort, String categoryUuid, String country,
            String status, BigDecimal minPrice, BigDecimal maxPrice) {
        productSearchValidator.validatePageNumber(page);
        String validKeyword = productSearchValidator.validateKeyword(keyword);
        ProductSortType sortType = productListValidator.validateSortType(sort);
        String topCategoryUuid = productFilterResolver.resolveTopCategoryUuid(categoryUuid);
        String countryName = productFilterResolver.resolveCountryName(country);
        Status productStatus = productFilterResolver.resolveStatus(status);
        productListValidator.validatePriceRange(minPrice, maxPrice);

        List<String> keywords = Arrays.stream(validKeyword.split(KEYWORD_DELIMITER_REGEX))
                .map(String::trim)
                .filter((token) -> !token.isBlank())
                .distinct()
                .toList();
        Pageable pageable = PageRequest.of(page - 1, PRODUCT_SEARCH_PAGE_SIZE);

        return ProductCardPageResponseDto.from(productCardMediaMapper.toMediaUrlCards(
                productSearchRepository.findProductCardsByKeywords(
                        keywords, topCategoryUuid, countryName, productStatus, minPrice, maxPrice,
                        sortType, pageable)));
    }

}
