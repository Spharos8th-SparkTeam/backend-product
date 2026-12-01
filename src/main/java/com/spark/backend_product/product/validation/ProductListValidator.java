package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.util.Arrays;
import org.springframework.stereotype.Component;

@Component
public class ProductListValidator {

    private static final int FIRST_PAGE = 1;

    public void validatePageNumber(int page) {
        if (page < FIRST_PAGE) {
            throw new BusinessException(ErrorCode.INVALID_PAGE_NUMBER);
        }
    }

    public ProductSortType validateSortType(String sort) {
        return ProductSortType.find(sort)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_SORT_TYPE));
    }

    public Status validateStatus(String status) {
        return Arrays.stream(Status.values())
                .filter((value) -> value.name().equalsIgnoreCase(status))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_STATUS));
    }

    public void validatePriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)) {
            throw new BusinessException(ErrorCode.INVALID_PRICE);
        }

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessException(ErrorCode.INVALID_PRICE_RANGE);
        }
    }

    public void validateTopCategoryExists(boolean topCategoryExists) {
        if (!topCategoryExists) {
            throw new BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND);
        }
    }

    public void validateCountryExists(boolean countryExists) {
        if (!countryExists) {
            throw new BusinessException(ErrorCode.INVALID_COUNTRY);
        }
    }

}
