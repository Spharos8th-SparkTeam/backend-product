package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.entity.custom.Status;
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

    public void validateCountryExists(boolean countryExists) {
        if (!countryExists) {
            throw new BusinessException(ErrorCode.INVALID_COUNTRY);
        }
    }

}
