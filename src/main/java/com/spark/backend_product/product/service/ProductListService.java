package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductListRepository;
import com.spark.backend_product.product.validation.ProductListValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductListService {

    private static final int PRODUCT_LIST_PAGE_SIZE = 25;
    private static final int COUNTRY_CATEGORY_DEPTH = 2;

    private final ProductListRepository productListRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductListValidator productListValidator;

    public ProductCardPageResponseDto getAllProducts(int page, String sort, String country) {
        productListValidator.validatePageNumber(page);
        ProductSortType sortType = productListValidator.validateSortType(sort);
        String countryName = resolveCountryName(country);

        Pageable pageable = PageRequest.of(page - 1, PRODUCT_LIST_PAGE_SIZE);

        return ProductCardPageResponseDto.from(
                findProductCards(sortType, countryName, pageable));
    }

    private String resolveCountryName(String country) {
        if (country == null || country.isBlank()) {
            return null;
        }

        String countryName = country.trim();
        productListValidator.validateCountryExists(productCategoryRepository
                .existsByDepthAndNameAndDeletedAtIsNull(COUNTRY_CATEGORY_DEPTH, countryName));

        return countryName;
    }

    private Page<ProductCardResponseDto> findProductCards(
            ProductSortType sortType, String countryName, Pageable pageable) {
        return switch (sortType) {
            case LATEST -> productListRepository
                    .findAllProductCardsLatest(countryName, pageable);
            case POPULAR -> productListRepository
                    .findAllProductCardsPopular(countryName, pageable);
            case PRICE_ASC -> productListRepository
                    .findAllProductCardsPriceAsc(countryName, pageable);
            case PRICE_DESC -> productListRepository
                    .findAllProductCardsPriceDesc(countryName, pageable);
        };
    }

}
