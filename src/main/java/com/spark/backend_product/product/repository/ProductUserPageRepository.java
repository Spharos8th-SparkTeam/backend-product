package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.custom.Status;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductUserPageRepository extends JpaRepository<ProductList, Long> {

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
                and l.sellerUuid = :userUuid
                and l.status = :status
            """;

    String PRODUCT_ORDER_BY_LATEST = """
            order by p.createdAt desc, p.productId desc
            """;

    @Query("select p from Product p where p.productUuid = :productUuid")
    Optional<Product> findProductByProductUuid(@Param("productUuid") String productUuid);

    @Query(PRODUCT_CARD_QUERY + PRODUCT_ORDER_BY_LATEST)
    List<ProductCardResponseDto> findFirstUserProductCards(
            @Param("userUuid") String userUuid, @Param("status") Status status,
            Pageable pageable);

    @Query(PRODUCT_CARD_QUERY + """
            and (p.createdAt < :cursorCreatedAt
                or (p.createdAt = :cursorCreatedAt and p.productId < :cursorProductId))
            """ + PRODUCT_ORDER_BY_LATEST)
    List<ProductCardResponseDto> findNextUserProductCards(
            @Param("userUuid") String userUuid, @Param("status") Status status,
            @Param("cursorCreatedAt") LocalDateTime cursorCreatedAt,
            @Param("cursorProductId") Long cursorProductId, Pageable pageable);

}
