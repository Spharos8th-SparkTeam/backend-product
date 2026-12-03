package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import org.springframework.stereotype.Component;

@Component
public class ProductSearchValidator {

    private static final int FIRST_PAGE = 1;
    private static final int MAX_KEYWORD_LENGTH = 50;

    public void validatePageNumber(int page) {
        if (page < FIRST_PAGE) {
            throw new BusinessException(ErrorCode.INVALID_PAGE_NUMBER);
        }
    }

    public String validateKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_SEARCH_KEYWORD);
        }

        String trimmedKeyword = keyword.trim();
        if (trimmedKeyword.length() > MAX_KEYWORD_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_SEARCH_KEYWORD);
        }

        return trimmedKeyword;
    }

}
