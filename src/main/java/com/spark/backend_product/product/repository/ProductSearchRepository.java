package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductSearchRepository {

    private static final String KEYWORD_PARAMETER_PREFIX = "keyword";
    private static final char LIKE_ESCAPE_CHARACTER = '!';

    private static final String PRODUCT_CARD_QUERY = """
            select new com.spark.backend_product.product.dto.response.ProductCardResponseDto(
                p.productUuid, m.fileName, p.title, p.price, l.status,
                coalesce(pc.wishCount, 0L),
                case when c.depth = 1 then c.name else cp.name end)
            from ProductList l
            join Product p on p.productUuid = l.productUuid
            left join ProductMedia m
                on m.productUuid = p.productUuid
                and m.thumbnailed = true
                and m.deletedAt is null
                and m.productMediaId = (
                    select min(m2.productMediaId)
                    from ProductMedia m2
                    where m2.productUuid = p.productUuid
                        and m2.thumbnailed = true
                        and m2.deletedAt is null)
            left join ProductCount pc on pc.productUuid = p.productUuid
            left join ProductCategory c on c.categoryUuid = l.categoryUuid
            left join c.parent cp
            where p.deletedAt is null
                and (%s)
            order by p.createdAt desc, p.productId desc
            """;

    private static final String PRODUCT_COUNT_QUERY = """
            select count(l)
            from ProductList l
            join Product p on p.productUuid = l.productUuid
            where p.deletedAt is null
                and (%s)
            """;

    private final EntityManager entityManager;

    public Page<ProductCardResponseDto> findProductCardsByKeywords(
            List<String> keywords, Pageable pageable) {
        String keywordCondition = createKeywordCondition(keywords.size());

        TypedQuery<ProductCardResponseDto> productCardQuery = entityManager.createQuery(
                PRODUCT_CARD_QUERY.formatted(keywordCondition), ProductCardResponseDto.class);
        TypedQuery<Long> productCountQuery = entityManager.createQuery(
                PRODUCT_COUNT_QUERY.formatted(keywordCondition), Long.class);

        for (int index = 0; index < keywords.size(); index++) {
            String likePattern = createLikePattern(keywords.get(index));
            productCardQuery.setParameter(KEYWORD_PARAMETER_PREFIX + index, likePattern);
            productCountQuery.setParameter(KEYWORD_PARAMETER_PREFIX + index, likePattern);
        }

        List<ProductCardResponseDto> productCards = productCardQuery
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        return new PageImpl<>(productCards, pageable, productCountQuery.getSingleResult());
    }

    private String createKeywordCondition(int keywordCount) {
        return IntStream.range(0, keywordCount)
                .mapToObj((index) -> "lower(p.title) like :" + KEYWORD_PARAMETER_PREFIX + index
                        + " escape '" + LIKE_ESCAPE_CHARACTER + "'")
                .reduce((left, right) -> left + " or " + right)
                .orElseThrow(() -> new IllegalArgumentException("keywords must not be empty"));
    }

    private String createLikePattern(String keyword) {
        String escapedKeyword = keyword.toLowerCase(Locale.ROOT)
                .replace(String.valueOf(LIKE_ESCAPE_CHARACTER),
                        "" + LIKE_ESCAPE_CHARACTER + LIKE_ESCAPE_CHARACTER)
                .replace("%", LIKE_ESCAPE_CHARACTER + "%")
                .replace("_", LIKE_ESCAPE_CHARACTER + "_");

        return "%" + escapedKeyword + "%";
    }

}
