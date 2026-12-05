package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductCreateValidator {

    private final ProductManageValidator productManageValidator;

    public void validateRequest(ProductManageCreateRequestDto request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.INVALID_PRODUCT_TITLE);
        }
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

    public Status validateStatusOrDefault(Status status) {
        if (status == null) {
            return Status.ON_SALE;
        }

        return status;
    }

}
