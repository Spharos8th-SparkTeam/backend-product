package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCategoryResponseDto;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.validation.ProductValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private static final int TOP_CATEGORY_DEPTH = 1;

    private final ProductCategoryRepository productCategoryRepository;
    private final ProductValidator productValidator;

    public List<ProductCategoryResponseDto> getTopProductCategories() {
        List<ProductCategory> productCategories = productCategoryRepository
                .findAllByDepthAndDeletedAtIsNullOrderByProductCategoryIdAsc(TOP_CATEGORY_DEPTH);

        productValidator.validateTopCategoriesExist(productCategories);

        return productCategories.stream()
                .map(ProductCategoryResponseDto::from)
                .toList();
    }

}
