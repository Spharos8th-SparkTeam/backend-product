package com.spark.backend_product.product.dto.response;

import com.spark.backend_product.product.entity.custom.Status;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProductDetailQueryDto {

    private String productUuid;
    private String title;
    private BigDecimal price;
    private String description;
    private LocalDateTime createdAt;
    private Status status;
    private String sellerUuid;
    private Long viewCount;
    private Long wishCount;
    private Integer categoryDepth;
    private String categoryName;
    private String parentCategoryName;

}
