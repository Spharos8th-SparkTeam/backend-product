package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.response.ProductMediaTempBulkDeleteResponseDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempDeleteResponseDto;
import com.spark.backend_product.product.service.ProductMediaTempDeleteService;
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

@Tag(name = "Product Media", description = "상품 미디어 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products/media")
public class ProductMediaTempDeleteController {

    private final ProductMediaTempDeleteService productMediaTempDeleteService;
    private final LoginMember loginMember;

    @Operation(summary = "사진/동영상 임시 미디어 단건 삭제",
            description = "판매 등록/수정 화면에서 개별 사진·동영상을 제거할 때 호출한다. "
                    + "본인 활성 TEMP(status=TEMP, deleted_at IS NULL)만 soft delete하며 status는 TEMP를 유지한다. "
                    + "CONFIRMED·다른 회원 TEMP·이미 삭제된 TEMP는 404(4402)다. "
                    + "mediaUuid가 없거나 36자가 아니면 400(4028)이다. "
                    + "S3 객체와 DB 물리 삭제는 즉시 하지 않는다. "
                    + "X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @DeleteMapping("/temp/{mediaUuid}")
    public ResponseEntity<ProductMediaTempDeleteResponseDto> deleteTempMedia(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @PathVariable String mediaUuid) {
        // FE: 등록/수정 화면에서 사진·동영상 개별 제거 버튼 클릭 시 본 API를 호출한다
        // FE: 성공 후 로컬 mediaUuid 목록에서 해당 항목을 제거하고 대표 이미지를 재계산한다
        UUID memberUuid = loginMember.requireMatching(memberId);
        ProductMediaTempDeleteResponseDto response =
                productMediaTempDeleteService.deleteTempMedia(memberUuid.toString(), mediaUuid);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "사진/동영상 임시 미디어 일괄 삭제",
            description = "판매 등록 취소·재진입 시 해당 회원의 활성 TEMP를 모두 soft delete한다. "
                    + "본인 status=TEMP이고 deleted_at IS NULL인 행만 대상이며 CONFIRMED는 제외한다. "
                    + "삭제 대상이 없어도 성공으로 처리한다. "
                    + "S3 객체와 DB 물리 삭제는 즉시 하지 않는다. "
                    + "X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @DeleteMapping("/temp")
    public ResponseEntity<ProductMediaTempBulkDeleteResponseDto> deleteAllTempMedias(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId) {
        // FE: 판매 등록 취소 또는 등록 화면 재진입 시 본 API를 호출한다
        // FE: 성공 후 로컬 mediaUuid 목록을 비우고 대표 이미지 상태를 초기화한다
        UUID memberUuid = loginMember.requireMatching(memberId);
        ProductMediaTempBulkDeleteResponseDto response =
                productMediaTempDeleteService.deleteAllTempMedias(memberUuid.toString());
        return ResponseEntity.ok(response);
    }
}
