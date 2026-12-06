package com.spark.backend_product.product.entity;

import com.spark.backend_product.common.entity.BaseEntity;
import com.spark.backend_product.product.entity.custom.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductList extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productListId;

    @Column(name = "seller_uuid", nullable = false, length = 36)
    private String sellerUuid;

    @Column(name = "category_uuid", nullable = false, length = 36)
    private String categoryUuid;

    @Column(name = "product_uuid", nullable = false, length = 36)
    private String productUuid;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.ON_SALE;

    public void updateProductList(String categoryUuid, Status status) {
        this.categoryUuid = categoryUuid;
        this.status = status;
    }

    public void updateStatus(Status status) {
        this.status = status;
    }

    public void markDeleted(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
