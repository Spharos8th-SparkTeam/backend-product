package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.request.ProductManageUpdateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageUpdateResponseDto;
import com.spark.backend_product.product.service.ProductUpdateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Manage", description = "상품 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductUpdateController {

    private final ProductUpdateService productUpdateService;
    private final LoginMember loginMember;

    @Operation(summary = "상품 수정",
            description = "판매 상품 관리의 판매 상품 수정 API이다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태, "
                    + "TEMP 미디어 UUID 목록(mediaUuids)을 받아 product/product_list/product_count/product_media를 "
                    + "단일 트랜잭션으로 수정한다. delivery_fee_included는 요청으로 받지 않으며 기본값 false(0)로 저장한다. "
                    + "mediaUuids는 /media/temp로 저장한 TEMP이며 1~10개, 사진(IMAGE) 최소 1개, 첫 사진(IMAGE)이 대표 이미지다. "
                    + "기존 product_media는 soft delete 후 TEMP를 product_media에 확정하고 status를 CONFIRMED로 변경한다. "
                    + "판매완료(SOLD) 상태를 유지하면 다른 필드와 미디어는 수정할 수 없고, "
                    + "판매중(ON_SALE)으로 변경하면 다른 필드와 미디어도 함께 수정할 수 있다. "
                    + "해당 상품의 판매자만 수정 가능하며, X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PutMapping("/{productUuid}")
    public ResponseEntity<ProductManageUpdateResponseDto> updateProduct(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @PathVariable String productUuid,
            @RequestBody ProductManageUpdateRequestDto request) {
        // FE: 수정 시 사진/동영상은 /media/temp 후 mediaUuid 목록을 업로드 순서대로 전달한다
        // FE: 대표 이미지 변경은 목록 앞쪽으로 재배치해 첫 항목이 썸네일이 되게 한다
        // FE: 판매완료 유지 수정에서는 mediaUuids를 보내지 않아도 된다
        UUID sellerId = loginMember.requireMatching(memberId);
        ProductManageUpdateResponseDto response =
                productUpdateService.updateProduct(sellerId.toString(), productUuid, request);
        return ResponseEntity.ok(response);
    }

}
