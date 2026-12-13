package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.response.ProductManageDeleteResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.repository.ProductDeleteRepository;
import com.spark.backend_product.product.repository.ProductMediaTempRepository;
import com.spark.backend_product.product.validation.ProductDeleteValidator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductDeleteService {

    private final ProductDeleteRepository productDeleteRepository;
    private final ProductMediaTempRepository productMediaTempRepository;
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

        // FE: 삭제 확인 모달에서 확정한 뒤에만 본 API를 호출하고, 성공 시 상품 목록 조회로 이동한다
        LocalDateTime deletedAt = LocalDateTime.now();
        product.markDeleted(deletedAt);
        productList.markDeleted(deletedAt);
        softDeleteProductMedias(productMedias, deletedAt);
        productDeleteRepository.deleteProductCount(productCount);
        productDeleteRepository.deleteProductWishesByProductUuid(validatedProductUuid);

        return ProductManageDeleteResponseDto.of(validatedProductUuid);
    }

    private void softDeleteProductMedias(List<ProductMedia> productMedias, LocalDateTime deletedAt) {
        // S3 object는 즉시 삭제하지 않고, soft delete 후 3개월 뒤 스케줄러가 S3·DB를 물리 삭제한다
        List<String> mediaUuids = new ArrayList<>(productMedias.size());
        for (ProductMedia productMedia : productMedias) {
            productMedia.markDeleted(deletedAt);
            mediaUuids.add(productMedia.getMediaUuid());
        }
        softDeleteConfirmedTemps(mediaUuids, deletedAt);
    }

    private void softDeleteConfirmedTemps(List<String> mediaUuids, LocalDateTime deletedAt) {
        List<ProductMediaTemp> confirmedTemps =
                productMediaTempRepository.findConfirmedByMediaUuids(mediaUuids);
        for (ProductMediaTemp confirmedTemp : confirmedTemps) {
            confirmedTemp.markDeleted(deletedAt);
        }
    }

}
