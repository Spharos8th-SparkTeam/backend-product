package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.response.ProductWishListResponseDto;
import com.spark.backend_product.product.service.ProductWishListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Wish", description = "상품 찜 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductWishListController {

    private final ProductWishListService productWishListService;
    private final LoginMember loginMember;

    @Operation(summary = "찜한 상품 목록 조회",
            description = "로그인한 회원이 찜한 상품을 최신 찜순으로 25개(5x5)씩 조회하는 커서 기반 무한 스크롤 API이다. "
                    + "첫 요청은 cursor 없이 호출하고, 이후에는 응답의 nextCursor를 cursor로 전달해 다음 25개를 조회한다. "
                    + "hasNext가 false이면 더 이상 조회할 상품이 없다. "
                    + "X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "존재하지 않는 cursor는 400(4013)이다. "
                    + "썸네일은 mediaUrl(MEDIA_BASE_URL+fileName), fileName(S3 key), fileSize, fileType을 포함한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @GetMapping("/wishes")
    public ResponseEntity<ProductWishListResponseDto> getWishProductList(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @Parameter(description = "이전 응답의 nextCursor. 생략하면 첫 25개를 조회한다",
                    example = "dddddddd-0000-4000-a000-000000000001")
            @RequestParam(required = false) String cursor) {
        UUID memberUuid = loginMember.requireMatching(memberId);
        ProductWishListResponseDto response =
                productWishListService.getWishProductList(memberUuid.toString(), cursor);
        return ResponseEntity.ok(response);
    }

}
