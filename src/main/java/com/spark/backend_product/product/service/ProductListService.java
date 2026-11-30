package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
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

    private final ProductListRepository productListRepository;
    private final ProductListValidator productListValidator;

    public ProductCardPageResponseDto getAllProducts(int page, String sort) {
        productListValidator.validatePageNumber(page);
        ProductSortType sortType = productListValidator.validateSortType(sort);

        Pageable pageable = PageRequest.of(page - 1, PRODUCT_LIST_PAGE_SIZE);

        return ProductCardPageResponseDto.from(findProductCards(sortType, pageable));
    }

    private Page<ProductCardResponseDto> findProductCards(
            ProductSortType sortType, Pageable pageable) {
        return switch (sortType) {
            case LATEST -> productListRepository.findAllProductCardsLatest(pageable);
            case POPULAR -> productListRepository.findAllProductCardsPopular(pageable);
            case PRICE_ASC -> productListRepository.findAllProductCardsPriceAsc(pageable);
            case PRICE_DESC -> productListRepository.findAllProductCardsPriceDesc(pageable);
        };
    }

}
