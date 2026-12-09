package com.spark.backend_product.product.entity.custom;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;

@Getter
public enum MediaFileType {

    IMAGE("이미지", Set.of("png", "jpg", "jpeg")),
    VIDEO("동영상", Set.of("mp4", "mov"));

    private final String description;
    private final Set<String> allowedExtensions;

    MediaFileType(String description, Set<String> allowedExtensions) {
        this.description = description;
        this.allowedExtensions = allowedExtensions;
    }

    public static Optional<MediaFileType> from(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter((type) -> type.name().equalsIgnoreCase(value.trim()))
                .findFirst();
    }

    public boolean supportsExtension(String extension) {
        if (extension == null || extension.isBlank()) {
            return false;
        }
        return allowedExtensions.contains(extension.toLowerCase(Locale.ROOT));
    }
}
