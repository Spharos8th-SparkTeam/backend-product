package com.spark.backend_product.product.repository;

import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductMediaTempRepository {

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
                .getResultList();
        return temps.stream().findFirst();
    }

    public List<ProductMediaTemp> findConfirmedByFileNames(Collection<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            return List.of();
        }

        return entityManager.createQuery(
                        """
                                select pmt
                                from ProductMediaTemp pmt
                                where pmt.fileName in :fileNames
                                    and pmt.status = :status
                                    and pmt.deletedAt is null
                                """,
                        ProductMediaTemp.class)
                .setParameter("fileNames", fileNames)
                .setParameter("status", MediaTempStatus.CONFIRMED)
                .getResultList();
    }

    public ProductMediaTemp save(ProductMediaTemp productMediaTemp) {
        entityManager.persist(productMediaTemp);
        return productMediaTemp;
    }
}
