package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductManageRepository {

    private final EntityManager entityManager;

    public Product saveProduct(Product product) {
        entityManager.persist(product);
        return product;
    }

    public ProductList saveProductList(ProductList productList) {
        entityManager.persist(productList);
        return productList;
    }

    public ProductCount saveProductCount(ProductCount productCount) {
        entityManager.persist(productCount);
        return productCount;
    }

    public ProductMedia saveProductMedia(ProductMedia productMedia) {
        entityManager.persist(productMedia);
        return productMedia;
    }

}
