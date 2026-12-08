package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.dto.response.ProductCategoryResponseDto;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductMainRepository;
import com.spark.backend_product.product.validation.ProductMainValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductMainService {

    private static final int TOP_CATEGORY_DEPTH = 1;

    private static final int MAIN_PRODUCT_CANDIDATE_COUNT = 25;
    private static final int MAIN_PRODUCT_DISPLAY_COUNT = 5;

    private final ProductCategoryRepository productCategoryRepository;
    private final ProductMainRepository productMainRepository;
    private final ProductMainValidator productMainValidator;
    private final ProductCardMediaMapper productCardMediaMapper;

    public List<ProductCategoryResponseDto> getTopProductCategories() {
        List<ProductCategory> productCategories = productCategoryRepository
                .findAllByDepthAndDeletedAtIsNullOrderByProductCategoryIdAsc(TOP_CATEGORY_DEPTH);

        productMainValidator.validateTopCategoriesExist(productCategories);

        return productCategories.stream()
                .map(ProductCategoryResponseDto::from)
                .toList();
    }

    public List<ProductCardResponseDto> getMainNewProducts() {
        List<ProductCardResponseDto> latestProducts = new ArrayList<>(productMainRepository
                .findLatestProductCards(Status.SOLD,
                        PageRequest.of(0, MAIN_PRODUCT_CANDIDATE_COUNT)));

        return productCardMediaMapper.toMediaUrlCards(pickRandomProducts(latestProducts));
    }

    public List<ProductCardResponseDto> getMainPopularProducts() {
        List<ProductCardResponseDto> popularProducts = new ArrayList<>(productMainRepository
                .findPopularProductCards(Status.SOLD,
                        PageRequest.of(0, MAIN_PRODUCT_CANDIDATE_COUNT)));

        return productCardMediaMapper.toMediaUrlCards(pickRandomProducts(popularProducts));
    }

    private List<ProductCardResponseDto> pickRandomProducts(
            List<ProductCardResponseDto> candidates) {
        List<ProductCardResponseDto> uniqueCandidates = new ArrayList<>(candidates.stream()
                .collect(Collectors.toMap(ProductCardResponseDto::getProductUuid,
                        Function.identity(), (first, second) -> first, LinkedHashMap::new))
                .values());

        Collections.shuffle(uniqueCandidates);

        int returnCount = Math.min(MAIN_PRODUCT_DISPLAY_COUNT, uniqueCandidates.size());

        return List.copyOf(uniqueCandidates.subList(0, returnCount));
    }

}
