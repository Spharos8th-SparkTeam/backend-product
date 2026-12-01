package com.spark.backend_product.product.service;

import com.spark.backend_product.product.dto.response.ProductCardPageResponseDto;
import com.spark.backend_product.product.repository.ProductSearchRepository;
import com.spark.backend_product.product.validation.ProductSearchValidator;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductSearchService {

    private static final int PRODUCT_SEARCH_PAGE_SIZE = 25;
    private static final String KEYWORD_DELIMITER_REGEX = "\\s+";

    private final ProductSearchRepository productSearchRepository;
    private final ProductSearchValidator productSearchValidator;

    public ProductCardPageResponseDto searchProducts(String keyword, int page) {
        productSearchValidator.validatePageNumber(page);
        String validKeyword = productSearchValidator.validateKeyword(keyword);

        List<String> keywords = Arrays.stream(validKeyword.split(KEYWORD_DELIMITER_REGEX))
                .distinct()
                .toList();
        Pageable pageable = PageRequest.of(page - 1, PRODUCT_SEARCH_PAGE_SIZE);

        return ProductCardPageResponseDto.from(
                productSearchRepository.findProductCardsByKeywords(keywords, pageable));
    }

}
