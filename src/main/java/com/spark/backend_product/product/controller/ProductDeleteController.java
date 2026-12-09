package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.response.ProductManageDeleteResponseDto;
import com.spark.backend_product.product.service.ProductDeleteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Manage", description = "상품 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductDeleteController {

    private final ProductDeleteService productDeleteService;
    private final LoginMember loginMember;

    @Operation(summary = "상품 삭제",
            description = "판매 상품 관리의 판매 상품 삭제 API이다. "
                    + "product/product_list/product_count/product_media/product_wish를 단일 트랜잭션으로 변경한다. "
                    + "product와 product_list, product_media는 soft delete로 DB에 유지하고, "
                    + "product_count와 product_wish는 hard delete한다. "
                    + "확정 미디어(product_media_temp CONFIRMED)도 product_media.media_uuid 기준으로 soft delete한다. "
                    + "S3 객체와 DB 물리 삭제는 즉시 하지 않으며 3개월 후 스케줄러에서 처리한다. "
                    + "해당 상품의 판매자만 삭제 가능하며, X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @DeleteMapping("/{productUuid}")
    public ResponseEntity<ProductManageDeleteResponseDto> deleteProduct(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @PathVariable String productUuid) {
        // FE: 삭제 전 최종 확인 모달을 띄우고, 확인 시에만 DELETE를 호출한다
        // FE: 삭제 성공 후 판매 상품 목록 조회 화면으로 이동한다
        UUID sellerId = loginMember.requireMatching(memberId);
        ProductManageDeleteResponseDto response =
                productDeleteService.deleteProduct(sellerId.toString(), productUuid);
        return ResponseEntity.ok(response);
    }

}
