package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductListRepository extends JpaRepository<ProductList, Long> {

    String PRODUCT_CARD_QUERY = """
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
            left join ProductCount pc on pc.productUuid = p.productUuid
            left join ProductCategory c on c.categoryUuid = l.categoryUuid
            left join c.parent cp
            where p.deletedAt is null
                and (:categoryUuid is null
                    or c.categoryUuid = :categoryUuid
                    or cp.categoryUuid = :categoryUuid)
                and (:country is null or (c.depth = 2 and c.name = :country))
                and (:status is null or l.status = :status)
                and (:minPrice is null or p.price >= :minPrice)
                and (:maxPrice is null or p.price <= :maxPrice)
            """;

    String PRODUCT_COUNT_QUERY = """
            select count(l)
            from ProductList l
            join Product p on p.productUuid = l.productUuid
            left join ProductCategory c on c.categoryUuid = l.categoryUuid
            left join c.parent cp
            where p.deletedAt is null
                and (:categoryUuid is null
                    or c.categoryUuid = :categoryUuid
                    or cp.categoryUuid = :categoryUuid)
                and (:country is null or (c.depth = 2 and c.name = :country))
                and (:status is null or l.status = :status)
                and (:minPrice is null or p.price >= :minPrice)
                and (:maxPrice is null or p.price <= :maxPrice)
            """;

    @Query(value = PRODUCT_CARD_QUERY + """
            order by p.createdAt desc, p.productId desc
            """,
            countQuery = PRODUCT_COUNT_QUERY)
    Page<ProductCardResponseDto> findAllProductCardsLatest(
            @Param("categoryUuid") String categoryUuid,
            @Param("country") String country, @Param("status") Status status,
            @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @Query(value = PRODUCT_CARD_QUERY + """
            order by coalesce(pc.wishCount, 0L) desc,
                coalesce(pc.viewCount, 0L) desc,
                p.productId desc
            """,
            countQuery = PRODUCT_COUNT_QUERY)
    Page<ProductCardResponseDto> findAllProductCardsPopular(
            @Param("categoryUuid") String categoryUuid,
            @Param("country") String country, @Param("status") Status status,
            @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @Query(value = PRODUCT_CARD_QUERY + """
            order by p.price asc, p.createdAt desc, p.productId desc
            """,
            countQuery = PRODUCT_COUNT_QUERY)
    Page<ProductCardResponseDto> findAllProductCardsPriceAsc(
            @Param("categoryUuid") String categoryUuid,
            @Param("country") String country, @Param("status") Status status,
            @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @Query(value = PRODUCT_CARD_QUERY + """
            order by p.price desc, p.createdAt desc, p.productId desc
            """,
            countQuery = PRODUCT_COUNT_QUERY)
    Page<ProductCardResponseDto> findAllProductCardsPriceDesc(
            @Param("categoryUuid") String categoryUuid,
            @Param("country") String country, @Param("status") Status status,
            @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

}
