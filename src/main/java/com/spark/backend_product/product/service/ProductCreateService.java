package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductCreateRepository;
import com.spark.backend_product.product.repository.ProductMediaTempRepository;
import com.spark.backend_product.product.validation.ProductCreateValidator;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductCreateService {

    private final ProductCreateRepository productCreateRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductMediaTempRepository productMediaTempRepository;
    private final ProductCreateValidator productCreateValidator;

    @Transactional
    public ProductManageCreateResponseDto createProduct(
            String sellerUuid, ProductManageCreateRequestDto request) {
        productCreateValidator.validateRequest(request);

        String title = productCreateValidator.validateTitle(request.getTitle());
        String description = productCreateValidator.validateDescription(request.getDescription());
        BigDecimal price = productCreateValidator.validatePrice(request.getPrice());
        String categoryUuid = productCreateValidator.validateCategoryUuid(request.getCategoryUuid());
        Status status = productCreateValidator.validateStatusOrDefault(request.getStatus());
        List<String> mediaUuids = productCreateValidator.validateMediaUuids(request.getMediaUuids());

        // FE: 등록 전 /media/temp로 TEMP 저장 후, 업로드 순서대로 mediaUuid 목록을 전달한다
        List<ProductMediaTemp> foundTemps =
                productMediaTempRepository.findActiveTempsByMemberUuidAndMediaUuids(sellerUuid, mediaUuids);
        List<ProductMediaTemp> orderedTemps =
                productCreateValidator.validateAndOrderTempMedias(mediaUuids, foundTemps);

        ProductCategory category = productCreateValidator.validateCountryCategoryExists(
                productCategoryRepository.findByCategoryUuidAndDeletedAtIsNull(categoryUuid));

        String productUuid = UUID.randomUUID().toString();

        productCreateRepository.saveProduct(Product.builder()
                .productUuid(productUuid)
                .title(title)
                .description(description)
                .price(price)
                .deliveryFeeIncluded(false)
                .build());

        productCreateRepository.saveProductList(ProductList.builder()
                .sellerUuid(sellerUuid)
                .categoryUuid(category.getCategoryUuid())
                .productUuid(productUuid)
                .status(status)
                .build());

        productCreateRepository.saveProductCount(ProductCount.builder()
                .productUuid(productUuid)
                .wishCount(0L)
                .viewCount(0L)
                .build());

        confirmTempMedias(productUuid, orderedTemps);

        return ProductManageCreateResponseDto.of(productUuid);
    }

    private void confirmTempMedias(String productUuid, List<ProductMediaTemp> orderedTemps) {
        boolean thumbnailAssigned = false;
        for (int index = 0; index < orderedTemps.size(); index++) {
            ProductMediaTemp temp = orderedTemps.get(index);
            int sortOrder = index + 1;
            boolean thumbnailed =
                    !thumbnailAssigned && MediaFileType.IMAGE.name().equals(temp.getFileType());
            if (thumbnailed) {
                thumbnailAssigned = true;
            }

            productCreateRepository.saveProductMedia(ProductMedia.builder()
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

}
