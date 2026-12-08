package com.spark.backend_product.product.service;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.response.ProductMediaTempBulkDeleteResponseDto;
import com.spark.backend_product.product.dto.response.ProductMediaTempDeleteResponseDto;
import com.spark.backend_product.product.entity.ProductMediaTemp;
import com.spark.backend_product.product.repository.ProductMediaTempDeleteRepository;
import com.spark.backend_product.product.validation.ProductMediaTempDeleteValidator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductMediaTempDeleteService {

    private final ProductMediaTempDeleteRepository productMediaTempDeleteRepository;
    private final ProductMediaTempDeleteValidator productMediaTempDeleteValidator;

    @Transactional
    public ProductMediaTempDeleteResponseDto deleteTempMedia(String memberUuid, String mediaUuid) {
        // FE: 등록/수정 화면에서 개별 미디어 제거 시에만 호출하고, 성공 후 로컬 목록에서 해당 항목을 뺀다
        // FE: 대표 이미지가 삭제되면 남은 목록의 첫 항목을 대표로 재지정한다
        String validatedMediaUuid = productMediaTempDeleteValidator.validateMediaUuid(mediaUuid);
        ProductMediaTemp temp = productMediaTempDeleteRepository
                .findActiveTempByMemberUuidAndMediaUuid(memberUuid, validatedMediaUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEDIA_TEMP_NOT_FOUND));

        // S3 object는 즉시 삭제하지 않고, soft delete 후 스케줄러가 물리 삭제한다
        temp.markDeleted(LocalDateTime.now());
        return ProductMediaTempDeleteResponseDto.of(temp.getMediaUuid());
    }

    @Transactional
    public ProductMediaTempBulkDeleteResponseDto deleteAllTempMedias(String memberUuid) {
        // FE: 판매 등록 취소 또는 등록 화면 재진입 시 호출해 이전 TEMP를 정리한다
        // FE: 성공 후 로컬 mediaUuid 목록을 비우고 대표 이미지 상태를 초기한다
        List<ProductMediaTemp> activeTemps =
                productMediaTempDeleteRepository.findActiveTempsByMemberUuid(memberUuid);

        LocalDateTime deletedAt = LocalDateTime.now();
        List<String> deletedMediaUuids = new ArrayList<>(activeTemps.size());
        for (ProductMediaTemp temp : activeTemps) {
            // S3 object는 즉시 삭제하지 않고, soft delete 후 스케줄러가 물리 삭제한다
            temp.markDeleted(deletedAt);
            deletedMediaUuids.add(temp.getMediaUuid());
        }
        return ProductMediaTempBulkDeleteResponseDto.of(deletedMediaUuids);
    }
}
