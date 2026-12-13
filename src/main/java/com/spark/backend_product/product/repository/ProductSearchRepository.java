package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.request.ProductSortType;
import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.custom.Status;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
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
                p.productUuid, m.fileName, m.fileName, m.fileSize, m.fileType,
                p.title, p.price, l.status,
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
                %s
            order by %s
            """;

    private static final String PRODUCT_COUNT_QUERY = """
            select count(l)
            from ProductList l
            join Product p on p.productUuid = l.productUuid
            left join ProductCategory c on c.categoryUuid = l.categoryUuid
            left join c.parent cp
            where p.deletedAt is null
                and (%s)
                %s
            """;

    private static final String CATEGORY_CONDITION = """
            and (c.categoryUuid = :categoryUuid or cp.categoryUuid = :categoryUuid)
            """;
    private static final String COUNTRY_CONDITION = "and (c.depth = 2 and c.name = :country)";
    private static final String STATUS_CONDITION = "and l.status = :status";
    private static final String MIN_PRICE_CONDITION = "and p.price >= :minPrice";
    private static final String MAX_PRICE_CONDITION = "and p.price <= :maxPrice";

    private final EntityManager entityManager;

    public Page<ProductCardResponseDto> findProductCardsByKeywords(
            List<String> keywords, String categoryUuid, String country, Status status,
            BigDecimal minPrice, BigDecimal maxPrice, ProductSortType sortType,
            Pageable pageable) {
        String keywordCondition = createKeywordCondition(keywords.size());
        String filterCondition = createFilterCondition(
                categoryUuid, country, status, minPrice, maxPrice);

        TypedQuery<ProductCardResponseDto> productCardQuery = entityManager.createQuery(
                PRODUCT_CARD_QUERY.formatted(
                        keywordCondition, filterCondition, createOrderBy(sortType)),
                ProductCardResponseDto.class);
        TypedQuery<Long> productCountQuery = entityManager.createQuery(
                PRODUCT_COUNT_QUERY.formatted(keywordCondition, filterCondition), Long.class);

        for (int index = 0; index < keywords.size(); index++) {
            String likePattern = createLikePattern(keywords.get(index));
            productCardQuery.setParameter(KEYWORD_PARAMETER_PREFIX + index, likePattern);
            productCountQuery.setParameter(KEYWORD_PARAMETER_PREFIX + index, likePattern);
        }
        setFilterParameters(productCardQuery, categoryUuid, country, status, minPrice, maxPrice);
        setFilterParameters(productCountQuery, categoryUuid, country, status, minPrice, maxPrice);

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
                .reduce((left, right) -> left + " and " + right)
                .orElseThrow(() -> new IllegalArgumentException("keywords must not be empty"));
    }

    private String createFilterCondition(
            String categoryUuid, String country, Status status,
            BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder condition = new StringBuilder();
        if (categoryUuid != null) {
            condition.append(CATEGORY_CONDITION).append(' ');
        }
        if (country != null) {
            condition.append(COUNTRY_CONDITION).append(' ');
        }
        if (status != null) {
            condition.append(STATUS_CONDITION).append(' ');
        }
        if (minPrice != null) {
            condition.append(MIN_PRICE_CONDITION).append(' ');
        }
        if (maxPrice != null) {
            condition.append(MAX_PRICE_CONDITION).append(' ');
        }

        return condition.toString();
    }

    private void setFilterParameters(
            TypedQuery<?> query, String categoryUuid, String country, Status status,
            BigDecimal minPrice, BigDecimal maxPrice) {
        if (categoryUuid != null) {
            query.setParameter("categoryUuid", categoryUuid);
        }
        if (country != null) {
            query.setParameter("country", country);
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        if (minPrice != null) {
            query.setParameter("minPrice", minPrice);
        }
        if (maxPrice != null) {
            query.setParameter("maxPrice", maxPrice);
        }
    }

    private String createOrderBy(ProductSortType sortType) {
        return switch (sortType) {
            case LATEST -> "p.createdAt desc, p.productId desc";
            case POPULAR -> "coalesce(pc.wishCount, 0L) desc, coalesce(pc.viewCount, 0L) desc, "
                    + "p.productId desc";
            case PRICE_ASC -> "p.price asc, p.createdAt desc, p.productId desc";
            case PRICE_DESC -> "p.price desc, p.createdAt desc, p.productId desc";
        };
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
