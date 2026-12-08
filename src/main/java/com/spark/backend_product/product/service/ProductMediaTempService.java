package com.spark.backend_product.product.service;

import com.spark.backend_product.common.config.MediaProperties;
import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductMediaTempCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempCreateResponseDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempDeleteResponseDto;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import com.spark.backend_product.product.repository.ProductMediaTempRepository;
import com.spark.backend_product.product.validation.ProductMediaTempValidator;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductMediaTempService {

    private final ProductMediaTempRepository productMediaTempRepository;
    private final ProductMediaTempValidator productMediaTempValidator;
    private final MediaProperties mediaProperties;

    @Transactional
    public ProductMediaTempCreateResponseDto createTempMedia(
            String memberUuid,
            ProductMediaTempCreateRequestDto request) {
        // FE: Next 서버에서 Presigned URL 발급 후 S3 PUT 완료된 파일 정보만 전달한다
        // FE: 업로드 URL 요청/발급과 S3 직접 업로드는 프론트·Next 영역에서 처리한다
        productMediaTempValidator.validateRequest(request);

        MediaFileType fileType = productMediaTempValidator.validateFileType(request.getFileType());
        String fileName = productMediaTempValidator.validateFileName(request.getFileName(), fileType);
        Long fileSize = productMediaTempValidator.validateFileSize(request.getFileSize());

        long currentTempCount = productMediaTempRepository.countActiveTempByMemberUuid(memberUuid);
        productMediaTempValidator.validateTempMediaCount(currentTempCount);

        String mediaUuid = UUID.randomUUID().toString();
        ProductMediaTemp saved = productMediaTempRepository.save(ProductMediaTemp.builder()
                .mediaUuid(mediaUuid)
                .memberUuid(memberUuid)
                .fileType(fileType.name())
                .fileName(fileName)
                .fileSize(fileSize)
                .status(MediaTempStatus.TEMP)
                .build());

        String mediaUrl = mediaProperties.buildMediaUrl(saved.getFileName());
        return ProductMediaTempCreateResponseDto.of(
                saved.getMediaUuid(),
                mediaUrl,
                saved.getFileType(),
                saved.getFileName());
    }

    @Transactional
    public ProductMediaTempDeleteResponseDto deleteTempMedia(String memberUuid, String mediaUuid) {
        // FE: 등록/수정 화면에서 개별 미디어 제거 시에만 호출하고, 성공 후 로컬 목록에서 해당 항목을 뺀다
        // FE: 대표 이미지가 삭제되면 남은 목록의 첫 항목을 대표로 재지정한다
        String validatedMediaUuid = productMediaTempValidator.validateMediaUuid(mediaUuid);
        ProductMediaTemp temp = productMediaTempRepository
                .findActiveTempByMemberUuidAndMediaUuid(memberUuid, validatedMediaUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEDIA_TEMP_NOT_FOUND));

        // S3 object는 즉시 삭제하지 않고, soft delete 후 스케줄러가 물리 삭제한다
        temp.markDeleted(LocalDateTime.now());
        return ProductMediaTempDeleteResponseDto.of(temp.getMediaUuid());
    }
}
