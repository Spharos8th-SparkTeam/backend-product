package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.entity.ProductWish;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ProductWishListValidator {

    private static final int UUID_LENGTH = 36;

    public String validateCursor(String cursor) {
        if (cursor == null) {
            return null;
        }

        String trimmedCursor = cursor.trim();
        if (trimmedCursor.length() != UUID_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_CURSOR);
        }

        return trimmedCursor;
    }

    public ProductWish validateCursorWishExists(Optional<ProductWish> cursorWish) {
        return cursorWish.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CURSOR));
    }

}
