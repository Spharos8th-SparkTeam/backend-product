package com.spark.backend_product.product.entity;

import com.spark.backend_product.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductMedia extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productMediaId;

    @Column(name = "product_uuid", nullable = false, length = 36)
    private String productUuid;

    // 확정 원본 product_media_temp.media_uuid. 상품 삭제 시 CONFIRMED TEMP 한정에 사용한다
    @Column(name = "media_uuid", nullable = false, length = 36)
    private String mediaUuid;

    @Column(name = "thumbnailed", nullable = false)
    private boolean thumbnailed;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void updateMedia(
            boolean thumbnailed,
            Integer sortOrder,
            String fileType,
            String fileName,
            Long fileSize) {
        this.thumbnailed = thumbnailed;
        this.sortOrder = sortOrder;
        this.fileType = fileType;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }

    public void markDeleted(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
