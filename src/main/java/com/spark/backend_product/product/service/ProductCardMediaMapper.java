package com.spark.backend_product.product.service;

import com.spark.backend_product.common.config.MediaProperties;
import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductCardMediaMapper {

    private final MediaProperties mediaProperties;

    public ProductCardResponseDto toMediaUrlCard(ProductCardResponseDto card) {
        return new ProductCardResponseDto(
                card.getProductUuid(),
                mediaProperties.buildMediaUrl(card.getFileName()),
                card.getFileName(),
                card.getFileSize(),
                card.getFileType(),
                card.getTitle(),
                card.getPrice(),
                card.getStatus(),
                card.getWishCount(),
                card.getCategoryName());
    }

    public List<ProductCardResponseDto> toMediaUrlCards(List<ProductCardResponseDto> cards) {
        return cards.stream()
                .map(this::toMediaUrlCard)
                .toList();
    }

    public Page<ProductCardResponseDto> toMediaUrlCards(Page<ProductCardResponseDto> cards) {
        return cards.map(this::toMediaUrlCard);
    }

}
