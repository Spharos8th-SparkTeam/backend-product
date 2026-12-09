package com.spark.backend_product.product.validation;

import com.spark.backend_product.common.error.BusinessException;
import com.spark.backend_product.common.error.ErrorCode;
import org.springframework.stereotype.Component;

@Component
public class ProductMediaTempDeleteValidator {

    private static final int UUID_LENGTH = 36;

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
}
