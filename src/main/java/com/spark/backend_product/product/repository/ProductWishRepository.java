package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.Product;
import com.spark.backend_product.product.entity.ProductWish;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductWishRepository {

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

    public Optional<ProductWish> findByMemberUuidAndProductUuid(String memberUuid, String productUuid) {
        List<ProductWish> wishes = entityManager.createQuery(
                        """
                                select w
                                from ProductWish w
                                where w.memberUuid = :memberUuid
                                    and w.productUuid = :productUuid
                                """,
                        ProductWish.class)
                .setParameter("memberUuid", memberUuid)
                .setParameter("productUuid", productUuid)
                .getResultList();
        return wishes.stream().findFirst();
    }

    public ProductWish saveProductWish(ProductWish productWish) {
        entityManager.persist(productWish);
        return productWish;
    }

    public void deleteProductWish(ProductWish productWish) {
        entityManager.remove(productWish);
    }

    public int increaseWishCountByProductUuid(String productUuid) {
        return entityManager.createQuery(
                        """
                                update ProductCount pc
                                set pc.wishCount = pc.wishCount + 1
                                where pc.productUuid = :productUuid
                                """)
                .setParameter("productUuid", productUuid)
                .executeUpdate();
    }

    public int decreaseWishCountByProductUuid(String productUuid) {
        return entityManager.createQuery(
                        """
                                update ProductCount pc
                                set pc.wishCount = case
                                    when pc.wishCount > 0 then pc.wishCount - 1
                                    else 0
                                end
                                where pc.productUuid = :productUuid
                                """)
                .setParameter("productUuid", productUuid)
                .executeUpdate();
    }

    public Long findWishCountByProductUuid(String productUuid) {
        List<Long> wishCounts = entityManager.createQuery(
                        """
                                select coalesce(pc.wishCount, 0L)
                                from ProductCount pc
                                where pc.productUuid = :productUuid
                                """,
                        Long.class)
                .setParameter("productUuid", productUuid)
                .getResultList();
        return wishCounts.stream().findFirst().orElse(0L);
    }

}
