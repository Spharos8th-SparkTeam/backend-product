package com.spark.backend_product.product.constant;

/**
 * 이미지 미수신 시 사용하는 더미 미디어 기본값.
 * S3 연동 후 요청 이미지 저장으로 대체될 예정이다.
 */
public final class ProductDummyMedia {

    public static final String FILE_TYPE = "IMAGE";
    public static final String FILE_NAME = "/products/dummy/thumbnail-1.jpg";
    public static final long FILE_SIZE = 150000L;
    public static final int SORT_ORDER = 1;

    private ProductDummyMedia() {
    }

}
