package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.repository.ProductCategoryRepository;
import com.spark.backend_product.product.repository.ProductRepository;
import com.spark.backend_product.product.validation.ProductValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductCategoryRepository productCategoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductValidator productValidator;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("최신 상품 25개를 조회하고 그중 5개를 반환한다")
    void getMainNewProducts_returnsFiveFromLatestTwentyFive() {
        List<ProductCardResponseDto> latest = createProductCards(25);
        when(productRepository.findLatestProductCards(any(Pageable.class))).thenReturn(latest);

        List<ProductCardResponseDto> result = productService.getMainNewProducts();

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository).findLatestProductCards(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(25);
        assertThat(result).hasSize(5).doesNotHaveDuplicates().isSubsetOf(latest);
    }

    @Test
    @DisplayName("상품이 25개 미만이어도 5개를 반환한다")
    void getMainNewProducts_returnsFiveWhenLessThanTwentyFive() {
        List<ProductCardResponseDto> latest = createProductCards(23);
        when(productRepository.findLatestProductCards(any(Pageable.class))).thenReturn(latest);

        assertThat(productService.getMainNewProducts()).hasSize(5).isSubsetOf(latest);
    }

    @Test
    @DisplayName("상품이 5개 미만이면 있는 만큼만 반환한다")
    void getMainNewProducts_returnsAllWhenLessThanFive() {
        List<ProductCardResponseDto> latest = createProductCards(3);
        when(productRepository.findLatestProductCards(any(Pageable.class))).thenReturn(latest);

        assertThat(productService.getMainNewProducts()).hasSize(3).containsExactlyInAnyOrderElementsOf(latest);
    }

    @Test
    @DisplayName("상품이 없으면 빈 목록을 반환한다")
    void getMainNewProducts_returnsEmptyWhenNoProducts() {
        when(productRepository.findLatestProductCards(any(Pageable.class))).thenReturn(List.of());

        assertThat(productService.getMainNewProducts()).isEmpty();
    }

    private List<ProductCardResponseDto> createProductCards(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj((index) -> new ProductCardResponseDto(
                        "uuid-" + index, "/thumb-" + index, "title-" + index,
                        BigDecimal.valueOf(index), "ON_SALE"))
                .toList();
    }

}
