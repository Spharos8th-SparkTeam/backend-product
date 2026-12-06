package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductUpdateValidator {

    private static final int UUID_LENGTH = 36;

    private final ProductManageValidator productManageValidator;

    public void validateRequest(ProductManageUpdateRequestDto request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_TITLE);
        }
    }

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

    public String validateTitle(String title) {
        return productManageValidator.validateTitle(title);
    }

    public String validateDescription(String description) {
        return productManageValidator.validateDescription(description);
    }

    public BigDecimal validatePrice(BigDecimal price) {
        return productManageValidator.validatePrice(price);
    }

    public String validateCategoryUuid(String categoryUuid) {
        return productManageValidator.validateCategoryUuid(categoryUuid);
    }

    public ProductCategory validateCountryCategoryExists(Optional<ProductCategory> category) {
        return productManageValidator.validateCountryCategoryExists(category);
    }

    public Status validateStatusOrKeep(Status status, Status currentStatus) {
        if (status == null) {
            return currentStatus;
        }

        return status;
    }

    public void validateSellerOwnership(ProductList productList, String sellerUuid) {
        if (productList == null || !Objects.equals(productList.getSellerUuid(), sellerUuid)) {
            throw new BusinessException(ErrorCode.NOT_AUTHORIZED_OTHER);
        }
    }

    public void validateSoldProductOnlyStatusChange(
            Product product,
            ProductList productList,
            Status requestStatus,
            String title,
            String description,
            BigDecimal price,
            String categoryUuid) {
        if (productList.getStatus() != Status.SOLD) {
            return;
        }

        if (requestStatus == Status.ON_SALE) {
            return;
        }

        boolean titleChanged = !Objects.equals(product.getTitle(), title);
        boolean descriptionChanged = !Objects.equals(product.getDescription(), description);
        boolean priceChanged = product.getPrice().compareTo(price) != 0;
        boolean categoryChanged = !Objects.equals(productList.getCategoryUuid(), categoryUuid);

        if (titleChanged || descriptionChanged || priceChanged || categoryChanged) {
            throw new BusinessException(ErrorCode.PRODUCT_SOLD_NOT_UPDATABLE);
        }
    }

}
