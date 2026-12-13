package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.dto.response.ProductWishListResponseDto;
import com.spark.backend_product.product.entity.ProductWish;
import com.spark.backend_product.product.repository.ProductWishListRepository;
import com.spark.backend_product.product.validation.ProductWishListValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductWishListService {

    private static final int PRODUCT_WISH_LIST_PAGE_SIZE = 25;

    private final ProductWishListRepository productWishListRepository;
    private final ProductWishListValidator productWishListValidator;
    private final ProductCardMediaMapper productCardMediaMapper;

    public ProductWishListResponseDto getWishProductList(String memberUuid, String cursor) {
        String validCursor = productWishListValidator.validateCursor(cursor);

        Pageable pageable = PageRequest.of(0, PRODUCT_WISH_LIST_PAGE_SIZE + 1);
        List<ProductCardResponseDto> productCards = findProductCards(memberUuid, validCursor, pageable);

        boolean hasNext = productCards.size() > PRODUCT_WISH_LIST_PAGE_SIZE;
        List<ProductCardResponseDto> content = hasNext
                ? productCards.subList(0, PRODUCT_WISH_LIST_PAGE_SIZE)
                : productCards;

        return ProductWishListResponseDto.of(
                productCardMediaMapper.toMediaUrlCards(content),
                PRODUCT_WISH_LIST_PAGE_SIZE,
                hasNext);
    }

    private List<ProductCardResponseDto> findProductCards(
            String memberUuid, String cursor, Pageable pageable) {
        if (cursor == null) {
            return productWishListRepository.findFirstWishProductCards(memberUuid, pageable);
        }

        ProductWish cursorWish = productWishListValidator.validateCursorWishExists(
                productWishListRepository.findByMemberUuidAndProductUuid(memberUuid, cursor));

        return productWishListRepository.findNextWishProductCards(
                memberUuid, cursorWish.getCreatedAt(), cursorWish.getProductWishId(), pageable);
    }

}
