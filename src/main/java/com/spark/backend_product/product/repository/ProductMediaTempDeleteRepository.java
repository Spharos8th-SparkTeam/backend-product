package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductMediaTempDeleteRepository {

    private final EntityManager entityManager;

    public Optional<ProductMediaTemp> findActiveTempByMemberUuidAndMediaUuid(
            String memberUuid,
            String mediaUuid) {
        List<ProductMediaTemp> temps = entityManager.createQuery(
                        """
                                select pmt
                                from ProductMediaTemp pmt
                                where pmt.memberUuid = :memberUuid
                                    and pmt.mediaUuid = :mediaUuid
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                """,
                        ProductMediaTemp.class)
                .setParameter("memberUuid", memberUuid)
                .setParameter("mediaUuid", mediaUuid)
                .setParameter("status", MediaTempStatus.TEMP)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return temps.stream().findFirst();
    }

    public List<ProductMediaTemp> findActiveTempsByMemberUuid(String memberUuid) {
        return entityManager.createQuery(
                        """
                                select pmt
                                from ProductMediaTemp pmt
                                where pmt.memberUuid = :memberUuid
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                order by pmt.productMediaTempId asc
                                """,
                        ProductMediaTemp.class)
                .setParameter("memberUuid", memberUuid)
                .setParameter("status", MediaTempStatus.TEMP)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
    }
}
