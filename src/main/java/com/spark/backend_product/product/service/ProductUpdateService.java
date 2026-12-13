package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageUpdateResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductMediaTempRepository;
import com.spark.backend_product.product.repository.ProductUpdateRepository;
import com.spark.backend_product.product.validation.ProductUpdateValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductUpdateService {

    private final ProductUpdateRepository productUpdateRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductMediaTempRepository productMediaTempRepository;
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
                product,
                productList,
                status,
                title,
                description,
                price,
                category.getCategoryUuid(),
                request.getMediaUuids());

        boolean soldStatusOnlyUpdate = currentStatus == Status.SOLD && status != Status.ON_SALE;
        if (soldStatusOnlyUpdate) {
            productList.updateStatus(status);
            product.updateProductInfo(
                    product.getTitle(), product.getDescription(), product.getPrice(), false);
        } else {
            product.updateProductInfo(title, description, price, false);
            productList.updateProductList(category.getCategoryUuid(), status);

            // FE: 수정 전 /media/temp로 TEMP 저장 후, 업로드 순서대로 mediaUuid 목록을 전달한다
            List<String> mediaUuids = productUpdateValidator.validateMediaUuids(request.getMediaUuids());
            List<ProductMediaTemp> foundTemps =
                    productMediaTempRepository.findActiveTempsByMemberUuidAndMediaUuids(
                            sellerUuid, mediaUuids);
            List<ProductMediaTemp> orderedTemps =
                    productUpdateValidator.validateAndOrderTempMedias(mediaUuids, foundTemps);
            replaceProductMedia(validatedProductUuid, productMedias, orderedTemps);
        }

        productCount.updateCounts(productCount.getWishCount(), productCount.getViewCount());

        return ProductManageUpdateResponseDto.of(validatedProductUuid);
    }

    private void replaceProductMedia(
            String productUuid,
            List<ProductMedia> existingMedias,
            List<ProductMediaTemp> orderedTemps) {
        LocalDateTime deletedAt = LocalDateTime.now();
        List<String> existingMediaUuids = new ArrayList<>(existingMedias.size());
        for (ProductMedia productMedia : existingMedias) {
            productMedia.markDeleted(deletedAt);
            existingMediaUuids.add(productMedia.getMediaUuid());
        }
        softDeleteConfirmedTemps(existingMediaUuids, deletedAt);

        boolean thumbnailAssigned = false;
        for (int index = 0; index < orderedTemps.size(); index++) {
            ProductMediaTemp temp = orderedTemps.get(index);
            int sortOrder = index + 1;
            boolean thumbnailed =
                    !thumbnailAssigned && MediaFileType.IMAGE.name().equals(temp.getFileType());
            if (thumbnailed) {
                thumbnailAssigned = true;
            }

            productUpdateRepository.saveProductMedia(ProductMedia.builder()
                    .productUuid(productUuid)
                    .mediaUuid(temp.getMediaUuid())
                    .thumbnailed(thumbnailed)
                    .sortOrder(sortOrder)
                    .fileType(temp.getFileType())
                    .fileName(temp.getFileName())
                    .fileSize(temp.getFileSize())
                    .build());

            temp.confirm();
        }
    }

    private void softDeleteConfirmedTemps(List<String> mediaUuids, LocalDateTime deletedAt) {
        List<ProductMediaTemp> confirmedTemps =
                productMediaTempRepository.findConfirmedByMediaUuids(mediaUuids);
        for (ProductMediaTemp confirmedTemp : confirmedTemps) {
            confirmedTemp.markDeleted(deletedAt);
        }
    }

}
