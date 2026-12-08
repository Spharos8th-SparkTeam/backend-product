package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.custom.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductMainRepository extends JpaRepository<Product, Long> {

    @Query("""
            select new com.spark.backend_product.product.dto.response.ProductCardResponseDto(
                p.productUuid, m.fileName, m.fileName, m.fileSize, m.fileType,
                p.title, p.price, l.status,
                coalesce(pc.wishCount, 0L),
                case when c.depth = 1 then c.name else cp.name end)
            from Product p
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
            where p.deletedAt is null
                and l.status <> :excludedStatus
            order by p.createdAt desc, p.productId desc
            """)
    List<ProductCardResponseDto> findLatestProductCards(
            @Param("excludedStatus") Status excludedStatus, Pageable pageable);

    @Query("""
            select new com.spark.backend_product.product.dto.response.ProductCardResponseDto(
                p.productUuid, m.fileName, m.fileName, m.fileSize, m.fileType,
                p.title, p.price, l.status,
                coalesce(pc.wishCount, 0L),
                case when c.depth = 1 then c.name else cp.name end)
            from Product p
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
            where p.deletedAt is null
                and l.status <> :excludedStatus
            order by coalesce(pc.wishCount, 0L) desc,
                coalesce(pc.viewCount, 0L) desc,
                p.productId desc
            """)
    List<ProductCardResponseDto> findPopularProductCards(
            @Param("excludedStatus") Status excludedStatus, Pageable pageable);

}
