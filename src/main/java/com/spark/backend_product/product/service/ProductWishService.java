package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.response.ProductWishResponseDto;
import com.spark.backend_product.product.entity.ProductWish;
import com.spark.backend_product.product.repository.ProductWishRepository;
import com.spark.backend_product.product.validation.ProductWishValidator;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductWishService {

    private final ProductWishRepository productWishRepository;
    private final ProductWishValidator productWishValidator;

    @Transactional
    public ProductWishResponseDto toggleProductWish(String memberUuid, String productUuid) {
        String validatedProductUuid = productWishValidator.validateProductUuid(productUuid);
        productWishValidator.validateProductExists(
                productWishRepository.findProductByUuid(validatedProductUuid));

        Optional<ProductWish> existingWish = productWishValidator.resolveExistingWish(
                productWishRepository.findByMemberUuidAndProductUuid(memberUuid, validatedProductUuid));

        if (existingWish.isPresent()) {
            return cancelWish(existingWish.get(), validatedProductUuid);
        }

        return registerWish(memberUuid, validatedProductUuid);
    }

    private ProductWishResponseDto registerWish(String memberUuid, String productUuid) {
        productWishRepository.saveProductWish(ProductWish.builder()
                .memberUuid(memberUuid)
                .productUuid(productUuid)
                .build());

        int updatedRows = productWishRepository.increaseWishCountByProductUuid(productUuid);
        if (updatedRows == 0) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        return ProductWishResponseDto.of(
                productUuid, true, productWishRepository.findWishCountByProductUuid(productUuid));
    }

    private ProductWishResponseDto cancelWish(ProductWish existingWish, String productUuid) {
        productWishRepository.deleteProductWish(existingWish);

        int updatedRows = productWishRepository.decreaseWishCountByProductUuid(productUuid);
        if (updatedRows == 0) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        return ProductWishResponseDto.of(
                productUuid, false, productWishRepository.findWishCountByProductUuid(productUuid));
    }

}
