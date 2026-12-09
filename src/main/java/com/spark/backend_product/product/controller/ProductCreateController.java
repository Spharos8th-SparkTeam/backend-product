package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.request.ProductManageCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductManageCreateResponseDto;
import com.spark.backend_product.product.service.ProductCreateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Manage", description = "상품 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductCreateController {

    private final ProductCreateService productCreateService;
    private final LoginMember loginMember;

    @Operation(summary = "상품 등록",
            description = "판매 등록 페이지의 상품 정보 등록 API이다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태, "
                    + "TEMP 미디어 UUID 목록(mediaUuids)을 받아 product/product_list/product_count/product_media를 "
                    + "단일 트랜잭션으로 생성한다. delivery_fee_included는 요청으로 받지 않으며 기본값 false(0)로 저장한다. "
                    + "mediaUuids는 /media/temp로 저장한 TEMP이며 1~10개, 사진(IMAGE) 최소 1개, 첫 사진(IMAGE)이 대표 이미지다. "
                    + "확정 시 product_media에 저장하고 TEMP status를 CONFIRMED로 변경한다. "
                    + "판매자는 X-Member-UUID 헤더로 전달하며, 게이트웨이가 서명한 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PostMapping
    public ResponseEntity<ProductManageCreateResponseDto> createProduct(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @RequestBody ProductManageCreateRequestDto request) {
        // FE: 사진/동영상 가져오기 완료 후 mediaUuid 목록을 업로드 순서대로 전달한다
        // FE: 대표 이미지 변경은 목록 앞쪽으로 재배치해 첫 항목이 썸네일이 되게 한다
        UUID sellerId = loginMember.requireMatching(memberId);
        ProductManageCreateResponseDto response = productCreateService.createProduct(sellerId.toString(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
