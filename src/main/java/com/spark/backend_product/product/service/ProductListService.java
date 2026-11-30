package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.repository.ProductListRepository;
import com.spark.backend_product.product.validation.ProductListValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductListService {

    private static final int PRODUCT_LIST_PAGE_SIZE = 25;

    private final ProductListRepository productListRepository;
    private final ProductListValidator productListValidator;

    public ProductCardPageResponseDto getAllProducts(int page) {
        productListValidator.validatePageNumber(page);

        return ProductCardPageResponseDto.from(productListRepository
                .findAllProductCardsLatest(PageRequest.of(page - 1, PRODUCT_LIST_PAGE_SIZE)));
    }

}
