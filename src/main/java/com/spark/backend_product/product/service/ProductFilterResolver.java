package com.spark.backend_product.product.service;

import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.validation.ProductListValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductFilterResolver {

    private static final int TOP_CATEGORY_DEPTH = 1;
    private static final int COUNTRY_CATEGORY_DEPTH = 2;
    private static final String ALL_STATUS = "all";

    private final ProductCategoryRepository productCategoryRepository;
    private final ProductListValidator productListValidator;

    public void validateTopCategoryExists(String categoryUuid) {
        productListValidator.validateTopCategoryExists(productCategoryRepository
                .existsByCategoryUuidAndDepthAndDeletedAtIsNull(
                        categoryUuid, TOP_CATEGORY_DEPTH));
    }

    public String resolveTopCategoryUuid(String categoryUuid) {
        if (categoryUuid == null || categoryUuid.isBlank()) {
            return null;
        }

        String topCategoryUuid = categoryUuid.trim();
        validateTopCategoryExists(topCategoryUuid);

        return topCategoryUuid;
    }

    public String resolveCountryName(String country) {
        if (country == null || country.isBlank()) {
            return null;
        }

        String countryName = country.trim();
        productListValidator.validateCountryExists(productCategoryRepository
                .existsByDepthAndNameAndDeletedAtIsNull(COUNTRY_CATEGORY_DEPTH, countryName));

        return countryName;
    }

    public Status resolveStatus(String status) {
        if (status == null || status.isBlank() || ALL_STATUS.equalsIgnoreCase(status.trim())) {
            return null;
        }

        return productListValidator.validateStatus(status.trim());
    }

}
