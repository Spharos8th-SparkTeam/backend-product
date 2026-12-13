package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    List<ProductCategory> findAllByDepthAndDeletedAtIsNullOrderByProductCategoryIdAsc(Integer depth);

    boolean existsByDepthAndNameAndDeletedAtIsNull(Integer depth, String name);

    boolean existsByCategoryUuidAndDepthAndDeletedAtIsNull(String categoryUuid, Integer depth);

    Optional<ProductCategory> findByCategoryUuidAndDeletedAtIsNull(String categoryUuid);

}
