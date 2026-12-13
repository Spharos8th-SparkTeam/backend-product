package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductDetailMediaQueryDto;
import com.spark.backend_product.product.dto.response.ProductDetailQueryDto;
import com.spark.backend_product.product.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductDetailRepository extends JpaRepository<Product, Long> {

    @Query("""
            select new com.spark.backend_product.product.dto.response.ProductDetailQueryDto(
                p.productUuid, p.title, p.price, p.description, p.createdAt,
                l.status, l.sellerUuid,
                coalesce(pc.viewCount, 0L), coalesce(pc.wishCount, 0L),
                c.depth, c.name, cp.name)
            from Product p
            join ProductList l on l.productUuid = p.productUuid
            left join ProductCount pc on pc.productUuid = p.productUuid
            left join ProductCategory c on c.categoryUuid = l.categoryUuid
            left join c.parent cp
            where p.productUuid = :productUuid
                and p.deletedAt is null
            """)
    Optional<ProductDetailQueryDto> findProductDetailByProductUuid(
            @Param("productUuid") String productUuid);

    @Query("""
            select new com.spark.backend_product.product.dto.response.ProductDetailMediaQueryDto(
                m.fileType, m.fileName, m.fileSize, m.sortOrder)
            from ProductMedia m
            where m.productUuid = :productUuid
                and m.deletedAt is null
            order by m.sortOrder asc, m.productMediaId asc
            """)
    List<ProductDetailMediaQueryDto> findMediasByProductUuid(
            @Param("productUuid") String productUuid);

    @Modifying(clearAutomatically = true)
    @Query("""
            update ProductCount pc
            set pc.viewCount = pc.viewCount + 1
            where pc.productUuid = :productUuid
            """)
    int increaseViewCountByProductUuid(@Param("productUuid") String productUuid);

}
