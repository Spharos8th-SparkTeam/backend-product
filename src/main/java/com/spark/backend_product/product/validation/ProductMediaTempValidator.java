package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import com.spark.backend_product.product.dto.request.ProductMediaTempCreateRequestDto;
import com.spark.backend_product.product.entity.custom.MediaFileType;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ProductMediaTempValidator {

    public static final int MAX_TEMP_MEDIA_COUNT = 10;
    private static final int UUID_LENGTH = 36;

    public void validateRequest(ProductMediaTempCreateRequestDto request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_TYPE);
        }
    }

    public String validateMediaUuid(String mediaUuid) {
        if (mediaUuid == null || mediaUuid.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_UUID);
        }

        String trimmedMediaUuid = mediaUuid.trim();
        if (trimmedMediaUuid.length() != UUID_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_UUID);
        }

        return trimmedMediaUuid;
    }

    public MediaFileType validateFileType(String fileType) {
        return MediaFileType.from(fileType)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_MEDIA_FILE_TYPE));
    }

    public String validateFileName(String fileName, MediaFileType fileType) {
        if (fileName == null || fileName.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_NAME);
        }

        String trimmed = fileName.trim();
        if (trimmed.length() > 255) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_NAME);
        }

        String extension = extractExtension(trimmed);
        if (!fileType.supportsExtension(extension)) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_EXTENSION);
        }
        return trimmed;
    }

    public Long validateFileSize(Long fileSize) {
        if (fileSize == null || fileSize <= 0L) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_SIZE);
        }
        return fileSize;
    }

    public void validateTempMediaCount(long currentCount) {
        if (currentCount >= MAX_TEMP_MEDIA_COUNT) {
            throw new BusinessException(ErrorCode.MEDIA_TEMP_LIMIT_EXCEEDED);
        }
    }

    private String extractExtension(String fileName) {
        int separatorIndex = fileName.lastIndexOf('.');
        if (separatorIndex < 0 || separatorIndex == fileName.length() - 1) {
            throw new BusinessException(ErrorCode.INVALID_MEDIA_FILE_EXTENSION);
        }
        return fileName.substring(separatorIndex + 1).toLowerCase(Locale.ROOT);
    }
}
