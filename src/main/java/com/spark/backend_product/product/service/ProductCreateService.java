package com.spark.backend_product.product.service;

import com.spark.backend_product.product.constant.ProductDummyMedia;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCategory;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductCreateRepository;
import com.spark.backend_product.product.validation.ProductCreateValidator;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductCreateService {

    private final ProductCreateRepository productCreateRepository;
    private final ProductCategoryRepository productCategoryRepository;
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

        // [현재 임시 처리 방식] 이미지 미수신, thumbnailed=1 더미 미디어 1건을 자동 생성한다
        // FE: 사진/동영상은 /media/temp로 TEMP 저장 후, 등록 시 mediaUuid 목록을 전달해야 한다
        // [향후 변경 계획] TEMP 확정 미디어로 product_media를 저장하고 더미 생성을 제거한다
        productCreateRepository.saveProductMedia(ProductMedia.builder()
                .productUuid(productUuid)
                .thumbnailed(true)
                .sortOrder(ProductDummyMedia.SORT_ORDER)
                .fileType(ProductDummyMedia.FILE_TYPE)
                .fileName(ProductDummyMedia.FILE_NAME)
                .fileSize(ProductDummyMedia.FILE_SIZE)
                .build());

        return ProductManageCreateResponseDto.of(productUuid);
    }

}
