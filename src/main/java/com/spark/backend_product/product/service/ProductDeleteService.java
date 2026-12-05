package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.response.ProductManageDeleteResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.repository.ProductDeleteRepository;
import com.spark.backend_product.product.validation.ProductDeleteValidator;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductDeleteService {

    private final ProductDeleteRepository productDeleteRepository;
    private final ProductDeleteValidator productDeleteValidator;

    @Transactional
    public ProductManageDeleteResponseDto deleteProduct(String sellerUuid, String productUuid) {
        String validatedProductUuid = productDeleteValidator.validateProductUuid(productUuid);

        Product product = productDeleteRepository.findProductByUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductList productList = productDeleteRepository.findProductListByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductCount productCount = productDeleteRepository.findProductCountByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductMedia> productMedias =
                productDeleteRepository.findProductMediaByProductUuid(validatedProductUuid);

        productDeleteValidator.validateSellerOwnership(productList, sellerUuid);

        LocalDateTime deletedAt = LocalDateTime.now();
        product.markDeleted(deletedAt);
        productList.markDeleted(deletedAt);
        softDeleteProductMedia(productMedias, deletedAt);
        productDeleteRepository.deleteProductCount(productCount);
        productDeleteRepository.deleteProductWishesByProductUuid(validatedProductUuid);

        return ProductManageDeleteResponseDto.of(validatedProductUuid);
    }

    private void softDeleteProductMedia(List<ProductMedia> productMedias, LocalDateTime deletedAt) {
        // [현재 임시 처리 방식] S3 연동 없이 product_media만 soft delete(deleted_at) 처리한다
        // [향후 변경 계획] S3 파일 삭제와 3개월 후 DB 물리 삭제를 스케줄러로 처리한다
        for (ProductMedia productMedia : productMedias) {
            productMedia.markDeleted(deletedAt);
        }
    }

}
