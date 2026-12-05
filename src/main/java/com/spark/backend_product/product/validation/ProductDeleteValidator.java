package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.entity.ProductList;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class ProductDeleteValidator {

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

    public void validateSellerOwnership(ProductList productList, String sellerUuid) {
        if (productList == null || !Objects.equals(productList.getSellerUuid(), sellerUuid)) {
            throw new BusinessException(ErrorCode.NOT_AUTHORIZED_OTHER);
        }
    }

}
