package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.response.ProductWishResponseDto;
import com.spark.backend_product.product.service.ProductWishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Wish", description = "상품 찜 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductWishController {

    private final ProductWishService productWishService;
    private final LoginMember loginMember;

    @Operation(summary = "상품 찜 등록 및 취소",
            description = "상품 찜을 토글한다. 동일 회원이 해당 상품을 찜하지 않았으면 product_wish를 추가하고 "
                    + "product_count.wish_count를 1 증가시킨다. 이미 찜한 상태면 product_wish를 삭제하고 "
                    + "wish_count를 1 감소시킨다. product_wish와 product_count는 단일 트랜잭션으로 처리한다. "
                    + "X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "productUuid가 없거나 36자가 아니면 400(4014), 없거나 삭제된 상품은 404(4401)이다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PostMapping("/{productUuid}/wishes")
    public ResponseEntity<ProductWishResponseDto> toggleProductWish(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @Parameter(description = "찜할 상품 UUID", example = "dddddddd-0000-4000-a000-000000000001")
            @PathVariable String productUuid) {
        UUID memberUuid = loginMember.requireMatching(memberId);
        ProductWishResponseDto response =
                productWishService.toggleProductWish(memberUuid.toString(), productUuid);
        return ResponseEntity.ok(response);
    }

}
