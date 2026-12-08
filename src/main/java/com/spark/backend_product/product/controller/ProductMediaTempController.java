package com.spark.backend_product.product.controller;

import com.spark.backend_product.common.auth.LoginMember;
import com.spark.backend_product.common.config.SwaggerConfig;
import com.spark.backend_product.product.dto.request.ProductMediaTempCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempCreateResponseDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempDeleteResponseDto;
import com.spark.backend_product.product.service.ProductMediaTempService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Product Media", description = "상품 미디어 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products/media")
public class ProductMediaTempController {

    private final ProductMediaTempService productMediaTempService;
    private final LoginMember loginMember;

    @Operation(summary = "사진/동영상 임시 미디어 저장",
            description = "판매 등록의 사진/동영상 가져오기 API이다. 프론트가 S3에 파일을 직접 업로드한 뒤 "
                    + "파일 메타(fileType, fileName, fileSize)를 전달하면 product_media_temp에 TEMP로 저장하고 "
                    + "mediaUrl을 응답한다. 사진(png/jpg/jpeg)·동영상(mp4/mov)만 허용하며 회원당 TEMP 최대 10개다. "
                    + "업로드 URL 발급과 S3 PUT은 Next/프론트 범위이며 이 API 호출 전에 완료되어야 한다. "
                    + "X-Member-UUID는 X-Internal-Token과 일치해야 한다. "
                    + "Swagger UI에서는 우측 상단 Authorize에 두 헤더를 설정한 뒤 호출한다.")
    @SecurityRequirement(name = SwaggerConfig.MEMBER_UUID_SCHEME)
    @SecurityRequirement(name = SwaggerConfig.INTERNAL_TOKEN_SCHEME)
    @PostMapping("/temp")
    public ResponseEntity<ProductMediaTempCreateResponseDto> createTempMedia(
            @Parameter(hidden = true)
            @RequestHeader(LoginMember.MEMBER_UUID_HEADER) UUID memberId,
            @RequestBody ProductMediaTempCreateRequestDto request) {
        // FE: 1) Next에 업로드 URL 요청 2) 응답 URL로 S3 PUT 3) 본 API로 파일 정보 저장
        // FE: 대표 이미지는 업로드 순서 첫 항목이며, 삭제는 프론트 목록 재정렬로 다음 항목이 승계한다
        // FE: 상품 등록 완료 시 TEMP mediaUuid 목록을 상품 등록 API로 전달해 product_media로 확정한다
        UUID memberUuid = loginMember.requireMatching(memberId);
        ProductMediaTempCreateResponseDto response =
                productMediaTempService.createTempMedia(memberUuid.toString(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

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
                productMediaTempService.deleteTempMedia(memberUuid.toString(), mediaUuid);
        return ResponseEntity.ok(response);
    }
}
