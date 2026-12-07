package com.spark.backend_product.common.error;

import lombok.Getter;

@Getter
public enum ErrorCode {

    //HTTP 400 BAD Request (code:4000~4099)
    MISSING_PATH_VARIABLE(400, 4000, "필수 경로 변수가 누락되었습니다"),
    EXTERNAL_CLIENT_ERROR(400, 4001, "외부 API 요청 오류"),
    EXTERNAL_CLIENT_ERROR_KAKAO(400, 4002, "카카오 API 요청 오류"),
    EXTERNAL_CLIENT_ERROR_GOOGLE(400, 4003, "구글 API 요청 오류"),
    EXTERNAL_CLIENT_ERROR_ODCLOUD(400, 4004, "공공데이터 요청 오류"),
    INVALID_PAGE_NUMBER(400, 4005, "페이지 번호는 1 이상이어야 합니다"),
    INVALID_SORT_TYPE(400, 4006, "지원하지 않는 정렬 방식입니다"),
    INVALID_COUNTRY(400, 4007, "지원하지 않는 국가입니다"),
    INVALID_STATUS(400, 4008, "지원하지 않는 판매 상태입니다"),
    INVALID_PRICE(400, 4009, "가격은 0 이상이어야 합니다"),
    INVALID_PRICE_RANGE(400, 4010, "최저가는 최고가보다 클 수 없습니다"),
    INVALID_SEARCH_KEYWORD(400, 4011, "검색어는 공백을 제외하고 1자 이상 50자 이하로 입력해야 합니다"),
    INVALID_USER_UUID(400, 4012, "유효하지 않은 유저 UUID입니다"),
    INVALID_CURSOR(400, 4013, "유효하지 않은 커서입니다"),
    INVALID_PRODUCT_UUID(400, 4014, "유효하지 않은 상품 UUID입니다"),
    INVALID_PRODUCT_TITLE(400, 4015, "상품명은 공란일 수 없으며 100자 이하여야 합니다"),
    INVALID_PRODUCT_DESCRIPTION(400, 4016, "상품 설명은 최소 10자 이상 입력해야 합니다"),
    INVALID_PRODUCT_PRICE(400, 4017, "가격은 0달러 이상 100만 달러 이하여야 합니다"),
    INVALID_CATEGORY_UUID(400, 4018, "유효하지 않은 카테고리 UUID입니다"),
    MISSING_MEMBER_UUID(400, 4019, "회원 식별자가 누락되었습니다"),
    PRODUCT_SOLD_NOT_UPDATABLE(400, 4020, "판매완료 상태를 유지하면 다른 필드는 수정할 수 없습니다"),
    INVALID_MEDIA_FILE_TYPE(400, 4021, "미디어 파일 유형은 IMAGE 또는 VIDEO여야 합니다"),
    INVALID_MEDIA_FILE_NAME(400, 4022, "미디어 파일명은 필수이며 255자 이하여야 합니다"),
    INVALID_MEDIA_FILE_SIZE(400, 4023, "미디어 파일 크기는 1 이상이어야 합니다"),
    INVALID_MEDIA_FILE_EXTENSION(400, 4024, "지원하지 않는 미디어 확장자입니다"),
    MEDIA_TEMP_LIMIT_EXCEEDED(400, 4025, "임시 미디어는 최대 10개까지 첨부할 수 있습니다"),
    INVALID_MEDIA_UUID_LIST(400, 4026, "미디어 UUID 목록은 1개 이상 10개 이하여야 합니다"),
    DUPLICATE_MEDIA_UUID(400, 4027, "중복된 미디어 UUID가 포함되어 있습니다"),
    INVALID_MEDIA_UUID(400, 4028, "유효하지 않은 미디어 UUID입니다"),
    MEDIA_IMAGE_REQUIRED(400, 4029, "사진은 최소 1개 이상 첨부해야 합니다"),

    //HTTP 401 Unauthorized (code:4100~4199)
    INVALID_JWT(401, 4100, "유효하지 않은 JWT 토큰입니다."),
    EXPIRED_JWT(401, 4101, "만료된 JWT 토큰입니다."),

    //HTTP 403 Forbidden (code:4300~4399)
    NOT_AUTHORIZED_OTHER(403, 4300, "권한이 없습니다"),

    //HTTP 404 Not Found (code:4400~4499)
    PRODUCT_CATEGORY_NOT_FOUND(404, 4400, "물품 카테고리를 찾을 수 없습니다"),
    PRODUCT_NOT_FOUND(404, 4401, "상품을 찾을 수 없습니다"),
    MEDIA_TEMP_NOT_FOUND(404, 4402, "임시 미디어를 찾을 수 없습니다"),

    //HTTP 500 InternalServer Error (code:5000~5099)
    INTERNAL_SERVER_ERROR(500,5000,"서버 내부 오류입니다"),

    //HTTP 502 Bad Gateway (code:5200~5299)
    EXTERNAL_SERVER_ERROR(502, 5200, "외부 API 서버 오류"),
    EXTERNAL_SERVER_ERROR_KAKAO(502, 5201, "카카오 API 서버 오류"),
    EXTERNAL_SERVER_ERROR_GOOGLE(502, 5202, "구글 API 서버 오류"),
    EXTERNAL_SERVER_ERROR_ODCLOUD(502, 5203, "공공데이터 서버 오류");

    private final int httpStatus;
    private final int code;
    private final String message;

    ErrorCode(int httpStatus, int code, String message){
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }
}