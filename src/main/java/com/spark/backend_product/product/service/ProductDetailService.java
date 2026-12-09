package com.spark.backend_product.product.service;

import com.spark.backend_product.common.config.MediaProperties;
import com.spark.backend_product.product.dto.response.ProductDetailMediaQueryDto;
import com.spark.backend_product.product.dto.response.ProductDetailMediaResponseDto;
import com.spark.backend_product.product.dto.response.ProductDetailQueryDto;
import com.spark.backend_product.product.dto.response.ProductDetailResponseDto;
import com.spark.backend_product.product.repository.ProductDetailRepository;
import com.spark.backend_product.product.validation.ProductDetailValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductDetailService {

    private static final int TOP_CATEGORY_DEPTH = 1;

    private final ProductDetailRepository productDetailRepository;
    private final ProductDetailValidator productDetailValidator;
    private final MediaProperties mediaProperties;

    @Transactional
    public ProductDetailResponseDto getProductDetail(String productUuid) {
        String validProductUuid = productDetailValidator.validateProductUuid(productUuid);

        ProductDetailQueryDto queryDto = productDetailValidator.validateProductExists(
                productDetailRepository.findProductDetailByProductUuid(validProductUuid));

        productDetailRepository.increaseViewCountByProductUuid(validProductUuid);

        List<ProductDetailMediaResponseDto> medias = productDetailRepository
                .findMediasByProductUuid(validProductUuid)
                .stream()
                .map(this::toMediaResponse)
                .toList();

        return ProductDetailResponseDto.of(
                queryDto,
                medias,
                resolveTopCategoryName(queryDto),
                resolveSubCategoryName(queryDto),
                queryDto.getViewCount() + 1);
    }

    private ProductDetailMediaResponseDto toMediaResponse(ProductDetailMediaQueryDto media) {
        return ProductDetailMediaResponseDto.of(
                mediaProperties.buildMediaUrl(media.getFileName()),
                media.getFileType(),
                media.getFileName(),
                media.getFileSize(),
                media.getSortOrder());
    }

    private String resolveTopCategoryName(ProductDetailQueryDto queryDto) {
        if (queryDto.getCategoryDepth() != null
                && queryDto.getCategoryDepth() > TOP_CATEGORY_DEPTH
                && queryDto.getParentCategoryName() != null) {
            return queryDto.getParentCategoryName();
        }

        return queryDto.getCategoryName();
    }

    private String resolveSubCategoryName(ProductDetailQueryDto queryDto) {
        if (queryDto.getCategoryDepth() != null
                && queryDto.getCategoryDepth() > TOP_CATEGORY_DEPTH) {
            return queryDto.getCategoryName();
        }

        return null;
    }

}
