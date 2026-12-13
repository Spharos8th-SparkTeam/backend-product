package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductListRepository;
import com.spark.backend_product.product.validation.ProductListValidator;
import java.math.BigDecimal;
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

    private final ProductListRepository productListRepository;
    private final ProductListValidator productListValidator;
    private final ProductFilterResolver productFilterResolver;
    private final ProductCardMediaMapper productCardMediaMapper;

    public ProductCardPageResponseDto getAllProducts(
            int page, String sort, String country, String status,
            BigDecimal minPrice, BigDecimal maxPrice) {
        return getProducts(null, page, sort, country, status, minPrice, maxPrice);
    }

    public ProductCardPageResponseDto getCategoryProducts(
            String categoryUuid, int page, String sort, String country, String status,
            BigDecimal minPrice, BigDecimal maxPrice) {
        productFilterResolver.validateTopCategoryExists(categoryUuid);

        return getProducts(categoryUuid, page, sort, country, status, minPrice, maxPrice);
    }

    private ProductCardPageResponseDto getProducts(
            String categoryUuid, int page, String sort, String country, String status,
            BigDecimal minPrice, BigDecimal maxPrice) {
        productListValidator.validatePageNumber(page);
        ProductSortType sortType = productListValidator.validateSortType(sort);
        String countryName = productFilterResolver.resolveCountryName(country);
        Status productStatus = productFilterResolver.resolveStatus(status);
        productListValidator.validatePriceRange(minPrice, maxPrice);

        Pageable pageable = PageRequest.of(page - 1, PRODUCT_LIST_PAGE_SIZE);

        return ProductCardPageResponseDto.from(productCardMediaMapper.toMediaUrlCards(
                findProductCards(
                        sortType, categoryUuid, countryName, productStatus,
                        minPrice, maxPrice, pageable)));
    }

    private Page<ProductCardResponseDto> findProductCards(
            ProductSortType sortType, String categoryUuid, String countryName, Status status,
            BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return switch (sortType) {
            case LATEST -> productListRepository.findAllProductCardsLatest(
                    categoryUuid, countryName, status, minPrice, maxPrice, pageable);
            case POPULAR -> productListRepository.findAllProductCardsPopular(
                    categoryUuid, countryName, status, minPrice, maxPrice, pageable);
            case PRICE_ASC -> productListRepository.findAllProductCardsPriceAsc(
                    categoryUuid, countryName, status, minPrice, maxPrice, pageable);
            case PRICE_DESC -> productListRepository.findAllProductCardsPriceDesc(
                    categoryUuid, countryName, status, minPrice, maxPrice, pageable);
        };
    }

}
