package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductWish;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ProductWishValidator {

    private static final int UUID_LENGTH = 36;

    public String validateProductUuid(String productUuid) {
        if (productUuid == null || productUuid.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_UUID);
        }

        String trimmedProductUuid = productUuid.trim();
        if (trimmedProductUuid.length() != UUID_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_UUID);
        }

        return trimmedProductUuid;
    }

    public Product validateProductExists(Optional<Product> product) {
        return product.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    public Optional<ProductWish> resolveExistingWish(Optional<ProductWish> existingWish) {
        return existingWish;
    }

}
