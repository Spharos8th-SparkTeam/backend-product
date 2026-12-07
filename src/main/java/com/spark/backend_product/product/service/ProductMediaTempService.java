package com.spark.backend_product.product.service;

import com.spark.backend_product.common.config.MediaProperties;
import com.spark.backend_product.product.dto.request.ProductMediaTempCreateRequestDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempCreateResponseDto;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import com.spark.backend_product.product.entity.custom.MediaTempStatus;
import com.spark.backend_product.product.repository.ProductMediaTempRepository;
import com.spark.backend_product.product.validation.ProductMediaTempValidator;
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
}
