package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.dto.response.ProductCardResponseDto;
import com.spark.backend_product.product.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // 대표 이미지가 없는 상품도 조회되도록 media는 left join
    @Query("""
            select new com.spark.backend_product.product.dto.response.ProductCardResponseDto(
                p.productUuid, m.fileName, p.title, p.price, l.status)
            from Product p
            join ProductList l on l.productUuid = p.productUuid
            left join ProductMedia m
                on m.productUuid = p.productUuid
                and m.thumbnailed = true
                and m.deletedAt is null
            where p.deletedAt is null
            order by p.createdAt desc, p.productId desc
            """)
    List<ProductCardResponseDto> findLatestProductCards(Pageable pageable);

}
