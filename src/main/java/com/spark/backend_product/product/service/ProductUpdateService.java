package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.constant.ProductDummyMedia;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageUpdateResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductUpdateRepository;
import com.spark.backend_product.product.validation.ProductUpdateValidator;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductUpdateService {

    private final ProductUpdateRepository productUpdateRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductUpdateValidator productUpdateValidator;

    @Transactional
    public ProductManageUpdateResponseDto updateProduct(
            String sellerUuid, String productUuid, ProductManageUpdateRequestDto request) {
        productUpdateValidator.validateRequest(request);
        String validatedProductUuid = productUpdateValidator.validateProductUuid(productUuid);

        Product product = productUpdateRepository.findProductByUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductList productList = productUpdateRepository.findProductListByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductCount productCount = productUpdateRepository.findProductCountByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductMedia> productMedias =
                productUpdateRepository.findProductMediaByProductUuid(validatedProductUuid);

        productUpdateValidator.validateSellerOwnership(productList, sellerUuid);

        String title = productUpdateValidator.validateTitle(request.getTitle());
        String description = productUpdateValidator.validateDescription(request.getDescription());
        BigDecimal price = productUpdateValidator.validatePrice(request.getPrice());
        String categoryUuid = productUpdateValidator.validateCategoryUuid(request.getCategoryUuid());
        Status status = productUpdateValidator.validateStatusOrKeep(
                request.getStatus(), productList.getStatus());

        ProductCategory category = productUpdateValidator.validateCountryCategoryExists(
                productCategoryRepository.findByCategoryUuidAndDeletedAtIsNull(categoryUuid));

        Status currentStatus = productList.getStatus();
        productUpdateValidator.validateSoldProductOnlyStatusChange(
                product, productList, status, title, description, price, category.getCategoryUuid());

        if (currentStatus == Status.SOLD && status != Status.ON_SALE) {
            productList.updateStatus(status);
            product.updateProductInfo(
                    product.getTitle(), product.getDescription(), product.getPrice(), false);
        } else {
            product.updateProductInfo(title, description, price, false);
            productList.updateProductList(category.getCategoryUuid(), status);
        }

        productCount.updateCounts(productCount.getWishCount(), productCount.getViewCount());
        refreshProductMedia(validatedProductUuid, productMedias);

        return ProductManageUpdateResponseDto.of(validatedProductUuid);
    }

    private void refreshProductMedia(String productUuid, List<ProductMedia> productMedias) {
        // [현재 임시 처리 방식] 이미지 미수신, 기존 product_media를 유지하거나 더미 1건을 갱신한다
        // [향후 변경 계획] S3 연동 후 요청 이미지로 product_media를 교체 저장하도록 변경한다
        if (productMedias.isEmpty()) {
            productUpdateRepository.saveProductMedia(ProductMedia.builder()
                    .productUuid(productUuid)
                    .thumbnailed(true)
                    .sortOrder(ProductDummyMedia.SORT_ORDER)
                    .fileType(ProductDummyMedia.FILE_TYPE)
                    .fileName(ProductDummyMedia.FILE_NAME)
                    .fileSize(ProductDummyMedia.FILE_SIZE)
                    .build());
            return;
        }

        for (ProductMedia productMedia : productMedias) {
            productMedia.updateMedia(
                    productMedia.isThumbnailed(),
                    productMedia.getSortOrder(),
                    productMedia.getFileType(),
                    productMedia.getFileName(),
                    productMedia.getFileSize());
        }
    }

}
