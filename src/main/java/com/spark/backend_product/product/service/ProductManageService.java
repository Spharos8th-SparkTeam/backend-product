package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.dto.response.ProductManageUpdateResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductManageRepository;
import com.spark.backend_product.product.validation.ProductManageValidator;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductManageService {

    private static final String DUMMY_MEDIA_FILE_TYPE = "IMAGE";
    private static final String DUMMY_MEDIA_FILE_NAME = "/products/dummy/thumbnail-1.jpg";
    private static final long DUMMY_MEDIA_FILE_SIZE = 150000L;
    private static final int DUMMY_MEDIA_SORT_ORDER = 1;

    private final ProductManageRepository productManageRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductManageValidator productManageValidator;

    @Transactional
    public ProductManageCreateResponseDto createProduct(
            String sellerUuid, ProductManageCreateRequestDto request) {
        productManageValidator.validateRequest(request);

        String title = productManageValidator.validateTitle(request.getTitle());
        String description = productManageValidator.validateDescription(request.getDescription());
        BigDecimal price = productManageValidator.validatePrice(request.getPrice());
        String categoryUuid = productManageValidator.validateCategoryUuid(request.getCategoryUuid());
        Status status = productManageValidator.validateStatusOrDefault(request.getStatus());

        ProductCategory category = productManageValidator.validateCountryCategoryExists(
                productCategoryRepository.findByCategoryUuidAndDeletedAtIsNull(categoryUuid));

        String productUuid = UUID.randomUUID().toString();

        productManageRepository.saveProduct(Product.builder()
                .productUuid(productUuid)
                .title(title)
                .description(description)
                .price(price)
                .deliveryFeeIncluded(false)
                .build());

        productManageRepository.saveProductList(ProductList.builder()
                .sellerUuid(sellerUuid)
                .categoryUuid(category.getCategoryUuid())
                .productUuid(productUuid)
                .status(status)
                .build());

        productManageRepository.saveProductCount(ProductCount.builder()
                .productUuid(productUuid)
                .wishCount(0L)
                .viewCount(0L)
                .build());

        // [현재 임시 처리 방식] 이미지 미수신, thumbnailed=1 더미 미디어 1건을 자동 생성한다
        // [향후 변경 계획] S3 연동 후 요청 이미지로 product_media를 저장하도록 변경한다
        productManageRepository.saveProductMedia(ProductMedia.builder()
                .productUuid(productUuid)
                .thumbnailed(true)
                .sortOrder(DUMMY_MEDIA_SORT_ORDER)
                .fileType(DUMMY_MEDIA_FILE_TYPE)
                .fileName(DUMMY_MEDIA_FILE_NAME)
                .fileSize(DUMMY_MEDIA_FILE_SIZE)
                .build());

        return ProductManageCreateResponseDto.of(productUuid);
    }

    @Transactional
    public ProductManageUpdateResponseDto updateProduct(
            String sellerUuid, String productUuid, ProductManageUpdateRequestDto request) {
        productManageValidator.validateRequest(request);
        String validatedProductUuid = productManageValidator.validateProductUuid(productUuid);

        Product product = productManageRepository.findProductByUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductList productList = productManageRepository.findProductListByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductCount productCount = productManageRepository.findProductCountByProductUuid(validatedProductUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        List<ProductMedia> productMedias =
                productManageRepository.findProductMediaByProductUuid(validatedProductUuid);

        productManageValidator.validateSellerOwnership(productList, sellerUuid);

        String title = productManageValidator.validateTitle(request.getTitle());
        String description = productManageValidator.validateDescription(request.getDescription());
        BigDecimal price = productManageValidator.validatePrice(request.getPrice());
        String categoryUuid = productManageValidator.validateCategoryUuid(request.getCategoryUuid());
        Status status = productManageValidator.validateStatusOrKeep(
                request.getStatus(), productList.getStatus());

        ProductCategory category = productManageValidator.validateCountryCategoryExists(
                productCategoryRepository.findByCategoryUuidAndDeletedAtIsNull(categoryUuid));

        Status currentStatus = productList.getStatus();
        productManageValidator.validateSoldProductOnlyStatusChange(
                product, productList, title, description, price, category.getCategoryUuid());

        if (currentStatus == Status.SOLD) {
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
            productManageRepository.saveProductMedia(ProductMedia.builder()
                    .productUuid(productUuid)
                    .thumbnailed(true)
                    .sortOrder(DUMMY_MEDIA_SORT_ORDER)
                    .fileType(DUMMY_MEDIA_FILE_TYPE)
                    .fileName(DUMMY_MEDIA_FILE_NAME)
                    .fileSize(DUMMY_MEDIA_FILE_SIZE)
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
