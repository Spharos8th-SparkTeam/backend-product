package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductCount;
import com.spark.backend_product.product.entity.ProductList;
import com.spark.backend_product.product.entity.ProductMedia;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductDeleteRepository {

    private final EntityManager entityManager;

    public Optional<Product> findProductByUuid(String productUuid) {
        List<Product> products = entityManager.createQuery(
                        """
                                select p
                                from Product p
                                where p.productUuid = :productUuid
                                    and p.deletedAt is null
                                """,
                        Product.class)
                .setParameter("productUuid", productUuid)
                .getResultList();
        return products.stream().findFirst();
    }

    public Optional<ProductList> findProductListByProductUuid(String productUuid) {
        List<ProductList> productLists = entityManager.createQuery(
                        """
                                select l
                                from ProductList l
                                where l.productUuid = :productUuid
                                    and l.deletedAt is null
                                """,
                        ProductList.class)
                .setParameter("productUuid", productUuid)
                .getResultList();
        return productLists.stream().findFirst();
    }

    public Optional<ProductCount> findProductCountByProductUuid(String productUuid) {
        List<ProductCount> productCounts = entityManager.createQuery(
                        """
                                select c
                                from ProductCount c
                                where c.productUuid = :productUuid
                                """,
                        ProductCount.class)
                .setParameter("productUuid", productUuid)
                .getResultList();
        return productCounts.stream().findFirst();
    }

    public List<ProductMedia> findProductMediaByProductUuid(String productUuid) {
        return entityManager.createQuery(
                        """
                                select m
                                from ProductMedia m
                                where m.productUuid = :productUuid
                                    and m.deletedAt is null
                                order by m.sortOrder asc
                                """,
                        ProductMedia.class)
                .setParameter("productUuid", productUuid)
                .getResultList();
    }

    public void deleteProductCount(ProductCount productCount) {
        entityManager.remove(productCount);
    }

    public int deleteProductWishesByProductUuid(String productUuid) {
        return entityManager.createQuery(
                        """
                                delete from ProductWish w
                                where w.productUuid = :productUuid
                                """)
                .setParameter("productUuid", productUuid)
                .executeUpdate();
    }

}
