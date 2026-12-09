package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.ProductWish;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductWishListRepository extends JpaRepository<ProductWish, Long> {

    String PRODUCT_CARD_QUERY = """
            select new com.spark.backend_product.product.dto.response.ProductCardResponseDto(
                p.productUuid, m.fileName, m.fileName, m.fileSize, m.fileType,
                p.title, p.price, l.status,
                coalesce(pc.wishCount, 0L),
                case when c.depth = 1 then c.name else cp.name end)
            from ProductWish w
            join Product p on p.productUuid = w.productUuid
            join ProductList l on l.productUuid = p.productUuid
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
            where w.memberUuid = :memberUuid
                and p.deletedAt is null
                and l.deletedAt is null
            """;

    String PRODUCT_ORDER_BY_WISH_LATEST = """
            order by w.createdAt desc, w.productWishId desc
            """;

    @Query("""
            select w
            from ProductWish w
            where w.memberUuid = :memberUuid
                and w.productUuid = :productUuid
            """)
    Optional<ProductWish> findByMemberUuidAndProductUuid(
            @Param("memberUuid") String memberUuid, @Param("productUuid") String productUuid);

    @Query(PRODUCT_CARD_QUERY + PRODUCT_ORDER_BY_WISH_LATEST)
    List<ProductCardResponseDto> findFirstWishProductCards(
            @Param("memberUuid") String memberUuid, Pageable pageable);

    @Query(PRODUCT_CARD_QUERY + """
            and (w.createdAt < :cursorCreatedAt
                or (w.createdAt = :cursorCreatedAt and w.productWishId < :cursorProductWishId))
            """ + PRODUCT_ORDER_BY_WISH_LATEST)
    List<ProductCardResponseDto> findNextWishProductCards(
            @Param("memberUuid") String memberUuid,
            @Param("cursorCreatedAt") LocalDateTime cursorCreatedAt,
            @Param("cursorProductWishId") Long cursorProductWishId,
            Pageable pageable);

}
