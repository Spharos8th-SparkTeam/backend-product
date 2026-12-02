package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.entity.Product;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ProductUserPageValidator {

    private static final int UUID_LENGTH = 36;

    public String validateUserUuid(String userUuid) {
        if (userUuid == null || userUuid.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_USER_UUID);
        }

        String trimmedUserUuid = userUuid.trim();
        if (trimmedUserUuid.length() != UUID_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_USER_UUID);
        }

        return trimmedUserUuid;
    }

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

    public Product validateCursorProductExists(Optional<Product> cursorProduct) {
        return cursorProduct.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CURSOR));
    }

}
