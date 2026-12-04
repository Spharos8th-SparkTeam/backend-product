package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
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
            String userUuid, ProductManageCreateRequestDto request) {
        // [현재 임시 처리 방식] 인증 미적용으로 경로 변수 userUuid를 판매자 식별자로 사용한다
        // [향후 변경 계획] SecurityContext 인증 정보로 판매자를 식별하도록 변경한다
        String sellerUuid = productManageValidator.validateUserUuid(userUuid);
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

}
