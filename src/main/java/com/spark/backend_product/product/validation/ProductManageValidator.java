package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class ProductManageValidator {

    private static final int UUID_LENGTH = 36;
    private static final int TITLE_MAX_LENGTH = 100;
    private static final int DESCRIPTION_MIN_LENGTH = 10;
    private static final int COUNTRY_CATEGORY_DEPTH = 2;
    private static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000");

    public void validateRequest(ProductManageCreateRequestDto request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_TITLE);
        }
    }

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
        if (title == null || title.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_TITLE);
        }

        String trimmedTitle = title.trim();
        if (trimmedTitle.length() > TITLE_MAX_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_TITLE);
        }

        return trimmedTitle;
    }

    public String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_DESCRIPTION);
        }

        String trimmedDescription = description.trim();
        if (trimmedDescription.length() < DESCRIPTION_MIN_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_DESCRIPTION);
        }

        return trimmedDescription;
    }

    public BigDecimal validatePrice(BigDecimal price) {
        if (price == null
                || price.compareTo(MIN_PRICE) < 0
                || price.compareTo(MAX_PRICE) > 0) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_PRICE);
        }

        return price;
    }

    public String validateCategoryUuid(String categoryUuid) {
        if (categoryUuid == null || categoryUuid.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_CATEGORY_UUID);
        }

        String trimmedCategoryUuid = categoryUuid.trim();
        if (trimmedCategoryUuid.length() != UUID_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_CATEGORY_UUID);
        }

        return trimmedCategoryUuid;
    }

    public ProductCategory validateCountryCategoryExists(Optional<ProductCategory> category) {
        ProductCategory foundCategory = category.orElseThrow(
                () -> new BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND));

        if (foundCategory.getDepth() == null
                || foundCategory.getDepth() != COUNTRY_CATEGORY_DEPTH) {
            throw new BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND);
        }

        return foundCategory;
    }

    public Status validateStatusOrDefault(Status status) {
        if (status == null) {
            return Status.ON_SALE;
        }

        return status;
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
            String title,
            String description,
            BigDecimal price,
            String categoryUuid) {
        if (productList.getStatus() != Status.SOLD) {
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
