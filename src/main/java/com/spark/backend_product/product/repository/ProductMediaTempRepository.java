package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductMediaTempRepository {

    private final EntityManager entityManager;

    public List<ProductMediaTemp> findActiveTempsByMemberUuidAndMediaUuids(
            String memberUuid,
            Collection<String> mediaUuids) {
        return entityManager.createQuery(
                        """
                                select pmt
                                from ProductMediaTemp pmt
                                where pmt.memberUuid = :memberUuid
                                    and pmt.mediaUuid in :mediaUuids
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                """,
                        ProductMediaTemp.class)
                .setParameter("memberUuid", memberUuid)
                .setParameter("mediaUuids", mediaUuids)
                .setParameter("status", MediaTempStatus.TEMP)
                .getResultList();
    }

    public List<ProductMediaTemp> findConfirmedByMediaUuids(Collection<String> mediaUuids) {
        if (mediaUuids == null || mediaUuids.isEmpty()) {
            return List.of();
        }

        return entityManager.createQuery(
                        """
                                select pmt
                                from ProductMediaTemp pmt
                                where pmt.mediaUuid in :mediaUuids
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                """,
                        ProductMediaTemp.class)
                .setParameter("mediaUuids", mediaUuids)
                .setParameter("status", MediaTempStatus.CONFIRMED)
                .getResultList();
    }
}
