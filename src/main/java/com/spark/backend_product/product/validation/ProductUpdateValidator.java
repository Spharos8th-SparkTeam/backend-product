package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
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
            String categoryUuid,
            List<String> mediaUuids) {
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
        boolean mediaProvided = mediaUuids != null && !mediaUuids.isEmpty();

        if (titleChanged || descriptionChanged || priceChanged || categoryChanged || mediaProvided) {
            throw new BusinessException(ErrorCode.PRODUCT_SOLD_NOT_UPDATABLE);
        }
    }

    public List<String> validateMediaUuids(List<String> mediaUuids) {
        if (mediaUuids == null || mediaUuids.isEmpty()
                || mediaUuids.size() > ProductMediaTempCreateValidator.MAX_TEMP_MEDIA_COUNT) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_UUID_LIST);
        }

        Set<String> uniqueMediaUuids = new HashSet<>();
        List<String> normalized = new ArrayList<>(mediaUuids.size());
        for (String mediaUuid : mediaUuids) {
            if (mediaUuid == null || mediaUuid.isBlank() || mediaUuid.trim().length() != UUID_LENGTH) {
                throw new BusinessException(ErrorCode.INVALID_MEDIA_UUID);
            }
            String trimmed = mediaUuid.trim();
            if (!uniqueMediaUuids.add(trimmed)) {
                throw new BusinessException(ErrorCode.DUPLICATE_MEDIA_UUID);
            }
            normalized.add(trimmed);
        }
        return normalized;
    }

    public List<ProductMediaTemp> validateAndOrderTempMedias(
            List<String> mediaUuids,
            List<ProductMediaTemp> foundTemps) {
        Map<String, ProductMediaTemp> tempByUuid = foundTemps.stream()
                .collect(Collectors.toMap(ProductMediaTemp::getMediaUuid, Function.identity()));

        List<ProductMediaTemp> ordered = new ArrayList<>(mediaUuids.size());
        boolean hasImage = false;
        for (String mediaUuid : mediaUuids) {
            ProductMediaTemp temp = tempByUuid.get(mediaUuid);
            if (temp == null) {
                throw new BusinessException(ErrorCode.MEDIA_TEMP_NOT_FOUND);
            }
            if (MediaFileType.IMAGE.name().equals(temp.getFileType())) {
                hasImage = true;
            }
            ordered.add(temp);
        }

        if (!hasImage) {
            throw new BusinessException(ErrorCode.MEDIA_IMAGE_REQUIRED);
        }
        return ordered;
    }

}
