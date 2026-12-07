package com.spark.backend_product.product.entity;

import com.spark.backend_product.common.entity.BaseEntity;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_media_temp")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductMediaTemp extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productMediaTempId;

    @Column(name = "media_uuid", nullable = false, length = 36, unique = true)
    private String mediaUuid;

    @Column(name = "member_uuid", nullable = false, length = 36)
    private String memberUuid;

    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private MediaTempStatus status = MediaTempStatus.TEMP;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void confirm() {
        this.status = MediaTempStatus.CONFIRMED;
    }

    public void markDeleted(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
