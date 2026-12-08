package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductMediaTempCreateRepository {

    private final EntityManager entityManager;

    public long countActiveTempByMemberUuid(String memberUuid) {
        return entityManager.createQuery(
                        """
                                select count(pmt)
                                from ProductMediaTemp pmt
                                where pmt.memberUuid = :memberUuid
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                """,
                        Long.class)
                .setParameter("memberUuid", memberUuid)
                .setParameter("status", MediaTempStatus.TEMP)
                .getSingleResult();
    }

    public ProductMediaTemp save(ProductMediaTemp productMediaTemp) {
        entityManager.persist(productMediaTemp);
        return productMediaTemp;
    }
}
