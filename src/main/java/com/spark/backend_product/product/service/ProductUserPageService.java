package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.dto.response.ProductUserPageResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.custom.Status;
import com.spark.backend_product.product.repository.ProductUserPageRepository;
import com.spark.backend_product.product.validation.ProductUserPageValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductUserPageService {

    private static final int PRODUCT_USER_PAGE_SIZE = 25;

    private final ProductUserPageRepository productUserPageRepository;
    private final ProductUserPageValidator productUserPageValidator;
    private final ProductCardMediaMapper productCardMediaMapper;

    public ProductUserPageResponseDto getUserSellingProducts(String userUuid, String cursor) {
        return getUserProductsByStatus(userUuid, cursor, Status.ON_SALE);
    }

    public ProductUserPageResponseDto getUserSoldProducts(String userUuid, String cursor) {
        return getUserProductsByStatus(userUuid, cursor, Status.SOLD);
    }

    private ProductUserPageResponseDto getUserProductsByStatus(
            String userUuid, String cursor, Status status) {
        String validUserUuid = productUserPageValidator.validateUserUuid(userUuid);
        String validCursor = productUserPageValidator.validateCursor(cursor);

        Pageable pageable = PageRequest.of(0, PRODUCT_USER_PAGE_SIZE + 1);
        List<ProductCardResponseDto> productCards = findProductCards(
                validUserUuid, validCursor, status, pageable);

        boolean hasNext = productCards.size() > PRODUCT_USER_PAGE_SIZE;
        List<ProductCardResponseDto> content = hasNext
                ? productCards.subList(0, PRODUCT_USER_PAGE_SIZE)
                : productCards;

        return ProductUserPageResponseDto.of(
                productCardMediaMapper.toMediaUrlCards(content),
                PRODUCT_USER_PAGE_SIZE,
                hasNext);
    }

    private List<ProductCardResponseDto> findProductCards(
            String userUuid, String cursor, Status status, Pageable pageable) {
        if (cursor == null) {
            return productUserPageRepository.findFirstUserProductCards(
                    userUuid, status, pageable);
        }

        Product cursorProduct = productUserPageValidator.validateCursorProductExists(
                productUserPageRepository.findProductByProductUuid(cursor));

        return productUserPageRepository.findNextUserProductCards(
                userUuid, status, cursorProduct.getCreatedAt(),
                cursorProduct.getProductId(), pageable);
    }

}
