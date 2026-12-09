# backend-product

ReSpark(글로벌 완구 중고거래 플랫폼)의 **상품 서비스**입니다. MSA 구조에서 상품 도메인을 담당합니다.

## 프로젝트 소개 및 목적

- 중고 완구 상품의 등록, 조회, 수정, 삭제와 카테고리, 찜 기능을 제공한다.
- 다른 서비스와는 각 서비스가 제공하는 API로만 통신한다.

## 주요 기능

기능 명세와 API 정의는 `docs`를 기준으로 한다.

- 상품 등록 / 수정 / 삭제 / 상세 조회
- 사진/동영상 임시 미디어 저장 / 단건·일괄 soft delete (S3 업로드 후 TEMP 메타 저장)
- 상품 목록 조회, 검색, 정렬(최신, 인기, 저가, 고가), 필터(물품 종류, 국가, 가격대, 판매 상태)
- 메인페이지 신상품 / 인기상품 조회
- 프로필(내 상점) 유저 판매중 / 판매완료 상품 조회 (커서 기반 무한 스크롤, 5x5)
- 카테고리 관리 (1차: 물품 종류, 2차: 국가)
- 상품 찜 등록 / 취소 / 목록 조회
- 대표 이미지 AI 감지 기반 시세 조회

### 구현 현황

| 기능 | 메소드 | URI | 비고 |
| :--- | :--- | :--- | :--- |
| 최상위 물품 카테고리 조회 | GET | `/api/v1/products/categories` | depth 1 카테고리만 조회 |
| 메인페이지 신상품 목록 조회 | GET | `/api/v1/products/main/new` | 최신 25개 중 랜덤 5개, 판매완료 제외, 같은 상품은 한 번만 반환(인기 상품 목록과는 겹칠 수 있음). 썸네일은 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileName`(S3 object key), `fileSize`, `fileType`을 포함한다 |
| 메인페이지 인기 상품 목록 조회 | GET | `/api/v1/products/main/popular` | 찜 수 → 조회수 순 상위 25개 중 랜덤 5개, 판매완료 제외, 같은 상품은 한 번만 반환(신상품 목록과는 겹칠 수 있음). 썸네일은 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileName`(S3 object key), `fileSize`, `fileType`을 포함한다 |
| 전체 상품 목록 조회 | GET | `/api/v1/products/categories/all?page=1&sort=latest&country=일본&status=on_sale&minPrice=10&maxPrice=100` | 페이지당 25개, `page`는 1부터 시작. `sort`는 `latest`(최신순, 기본값) / `popular`(찜 수 → 조회수) / `price_asc`(낮은 가격순) / `price_desc`(높은 가격순). `country`는 선택이며 일본, 중국, 대만, 미국, 덴마크, 체코, 독일 중 하나를 주면 해당 국가 상품만 조회한다(생략 시 전체 국가). `status`는 선택이며 `all`(전체, 기본값) / `on_sale`(판매중) / `reserved`(예약중) / `sold`(판매완료) 중 하나를 주면 해당 판매 상태의 상품만 조회한다. 그 외 값은 400(4008)이다. `minPrice`(최저가)와 `maxPrice`(최고가)는 선택이며 달러 단위 0 이상의 숫자다. 입력하면 최저가 이상 최고가 이하의 상품만 조회하고, 하나만 줘도 된다. 음수는 400(4009), 최저가가 최고가보다 크면 400(4010)이다. 상품 카드 썸네일은 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileName`(S3 object key), `fileSize`, `fileType`을 포함한다 |
| 카테고리 상품 목록 조회 | GET | `/api/v1/products/categories/{categoryUuid}?page=1&sort=latest&country=일본&status=on_sale&minPrice=10&maxPrice=100` | 전체 상품 목록 조회와 정렬, 페이징, 필터, 응답 형식이 같고 `categoryUuid`에 해당하는 1차 카테고리(물품 종류)의 상품만 조회한다. 존재하지 않거나 1차 카테고리가 아닌 UUID는 404(4400)이다 |
| 검색한 상품 목록 조회 | GET | `/api/v1/products?keyword=도자기 접시&page=1&sort=latest&categoryUuid={categoryUuid}&country=일본&status=on_sale&minPrice=10&maxPrice=100` | 상품명 기준 검색, 페이지당 25개이며 `page`는 1부터 시작. `keyword`는 필수이며 공백을 제외하고 1자 이상 50자 이하여야 한다. 검색어를 공백 기준으로 나눠 모든 키워드가 상품명에 포함된 상품만 조회한다(AND 조건, 대소문자 구분 없음). 연속 공백은 빈 키워드로 취급하지 않는다. 위반 시 400(4011)이다. 정렬(`sort`), 국가(`country`), 판매 상태(`status`), 가격대(`minPrice`, `maxPrice`)는 전체 상품 목록 조회와 같은 규칙이다. `categoryUuid`는 선택이며 1차 카테고리(물품 종류) UUID를 주면 해당 카테고리의 상품만 조회한다(생략 시 전체 카테고리). 존재하지 않거나 1차 카테고리가 아닌 UUID는 404(4400)이다. 상품 카드 썸네일 필드는 전체 상품 목록 조회와 동일하다 |
| 판매 상품 상세 조회 | GET | `/api/v1/products/{productUuid}` | `productUuid`에 해당하는 상품의 상세 정보를 조회한다. 응답은 상품 UUID, 사진/동영상 목록(`medias`, `sortOrder` 오름차순), 상품명, 가격(달러), 상세 설명, 조회수, 찜 수, 판매 상태, 1차 카테고리(물품 종류), 2차 카테고리(국가, 없으면 `null`), 등록 날짜, 판매자 UUID이다. 각 미디어는 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileType`, `fileName`(S3 object key), `fileSize`, `sortOrder`를 포함한다. 조회 성공 시 `product_count.view_count`를 1 증가시키며, 응답 조회수는 증가된 값을 반환한다. 판매자 UUID 외의 판매자 정보(닉네임, 별점 등)는 포함하지 않는다. `productUuid`가 없거나 36자가 아니면 400(4014), 존재하지 않거나 삭제된 상품은 404(4401)이며 조회수를 증가시키지 않는다 |
| 유저 판매중 상품 조회 | GET | `/api/v1/products/{userUuid}/sell?cursor={cursor}` | 커서 기반 무한 스크롤, 한 번에 25개(5x5). `userUuid`가 판매하는 상품 중 판매중(`ON_SALE`)인 상품만 최신 등록순으로 조회한다. 첫 요청은 `cursor` 없이 호출하고, 이후에는 응답의 `nextCursor`를 `cursor`로 전달한다. 응답은 `content`(상품 카드 목록), `size`, `hasNext`, `nextCursor`이며 `hasNext`가 `false`이면 `nextCursor`는 `null`이다. 상품 카드 썸네일은 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileName`(S3 object key), `fileSize`, `fileType`을 포함한다. `userUuid`가 36자가 아니면 400(4012), `cursor`가 36자가 아니거나 존재하지 않는 상품 UUID이면 400(4013)이다 |
| 유저 판매완료 상품 조회 | GET | `/api/v1/products/{userUuid}/sold?cursor={cursor}` | 커서 기반 무한 스크롤, 한 번에 25개(5x5). `userUuid`가 판매하는 상품 중 판매완료(`SOLD`)인 상품만 최신 등록순으로 조회한다. 요청·응답·검증 규칙은 유저 판매중 상품 조회와 동일하다 |
| 상품 등록 | POST | `/api/v1/products` | 요청 헤더 `X-Member-UUID`의 회원 UUID가 게이트웨이가 서명한 `X-Internal-Token`의 로그인 UUID와 일치할 때만 등록한다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태, `mediaUuids`(TEMP 미디어 UUID 목록)를 받아 `product`/`product_list`/`product_count`/`product_media`를 단일 트랜잭션으로 생성한다. `mediaUuids`는 1~10개이며 사진(`IMAGE`) 최소 1개가 필요하다. 목록 순서가 `sortOrder`가 되고 첫 항목이 대표 이미지(`thumbnailed=1`)다. 해당 TEMP는 `CONFIRMED`로 변경한다. 없거나 본인 TEMP가 아니면 404(4402), 사진이 없으면 400(4029)이다 |
| 사진/동영상 임시 미디어 저장 | POST | `/api/v1/products/media/temp` | 판매 등록의 사진/동영상 가져오기 API다. 프론트가 S3에 파일을 직접 업로드한 뒤 `fileType`/`fileName`(S3 object key)/`fileSize`를 전달하면 `product_media_temp`에 `TEMP`로 저장하고 `mediaUuid`·`mediaUrl`을 응답한다. `fileType`은 `IMAGE`(png/jpg/jpeg) 또는 `VIDEO`(mp4/mov)다. 회원당 `TEMP` 미삭제 미디어는 최대 10개다. `mediaUrl`은 `MEDIA_BASE_URL` + `fileName`으로 구성한다. 업로드 URL 발급과 S3 PUT은 Next/프론트 범위다. `X-Member-UUID`는 `X-Internal-Token`과 일치해야 한다 |
| 사진/동영상 임시 미디어 단건 삭제 | DELETE | `/api/v1/products/media/temp/{mediaUuid}` | 판매 등록/수정 화면에서 개별 사진·동영상을 제거할 때 호출한다. 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. 해당 회원의 활성 `TEMP`(`status=TEMP`, `deleted_at IS NULL`)만 soft delete하며 `deleted_at`을 채운다. `status`는 `TEMP`로 유지한다. `CONFIRMED`·다른 회원 TEMP·이미 삭제된 TEMP는 삭제하지 않으며 404(4402)다. `mediaUuid`가 없거나 36자가 아니면 400(4028)이다. S3 객체와 DB 물리 삭제는 즉시 하지 않는다 |
| 사진/동영상 임시 미디어 일괄 삭제 | DELETE | `/api/v1/products/media/temp` | 판매 등록 취소·재진입 시 해당 회원의 활성 `TEMP`를 모두 정리할 때 호출한다. 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. 본인 `status=TEMP`이고 `deleted_at IS NULL`인 행만 soft delete한다. `CONFIRMED`는 대상이 아니다. 삭제 대상이 없어도 성공으로 처리한다. S3 객체와 DB 물리 삭제는 즉시 하지 않는다 |
| 상품 수정 | PUT | `/api/v1/products/{productUuid}` | 해당 상품의 판매자만 수정한다. 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. 상품명, 설명, 가격, 2차 카테고리(국가), 판매 상태, `mediaUuids`(TEMP 미디어 UUID 목록)를 받아 `product`/`product_list`/`product_count`/`product_media`를 단일 트랜잭션으로 수정한다. `delivery_fee_included`는 요청으로 받지 않으며 `false(0)`로 저장한다. `mediaUuids`는 1~10개이며 사진(`IMAGE`) 최소 1개가 필요하다. 기존 `product_media`는 soft delete 후 TEMP를 확정 저장하고 status를 `CONFIRMED`로 변경한다. 목록 순서가 `sortOrder`가 되고 첫 항목이 대표 이미지(`thumbnailed=1`)다. 판매완료(`SOLD`) 상태를 유지한 채 다른 필드나 `mediaUuids`를 바꾸면 400(4020)이다. 판매중(`ON_SALE`)으로 바꾸면 다른 필드와 미디어도 함께 수정할 수 있다. 없거나 본인 TEMP가 아니면 404(4402), 사진이 없으면 400(4029)이다. `productUuid`가 없거나 36자가 아니면 400(4014), 없거나 삭제된 상품은 404(4401), 판매자가 아니면 403(4300)이다 |
| 상품 삭제 | DELETE | `/api/v1/products/{productUuid}` | 해당 상품의 판매자만 삭제한다. 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. `product`/`product_list`/`product_count`/`product_media`/`product_wish`를 단일 트랜잭션으로 변경한다. `product`/`product_list`/`product_media`는 soft delete로 DB에 유지하고, `product_count`와 `product_wish`는 hard delete한다. 확정 미디어(`product_media_temp` `CONFIRMED`)도 `file_name`(S3 object key) 기준으로 soft delete한다. S3 객체와 DB 물리 삭제는 즉시 하지 않으며 명세대로 3개월 후 스케줄러에서 처리한다. `productUuid`가 없거나 36자가 아니면 400(4014), 없거나 삭제된 상품은 404(4401), 판매자가 아니면 403(4300)이다 |
| 상품 찜 등록 및 취소 | POST | `/api/v1/products/{productUuid}/wishes` | 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. 동일 회원이 해당 상품을 찜하지 않았으면 `product_wish`를 추가하고 `product_count.wish_count`를 1 증가시킨다. 이미 찜한 상태면 `product_wish`를 삭제하고 `wish_count`를 1 감소시킨다. `product_wish`와 `product_count`는 단일 트랜잭션으로 처리한다. 응답은 `productUuid`, `wished`(등록 후 `true`/취소 후 `false`), `wishCount`(변경 후 찜 수)이다. `productUuid`가 없거나 36자가 아니면 400(4014), 없거나 삭제된 상품은 404(4401)이다 |
| 찜한 상품 목록 조회 | GET | `/api/v1/products/wishes?cursor={cursor}` | 요청 헤더 `X-Member-UUID`가 `X-Internal-Token` 로그인 UUID와 일치해야 한다. 해당 회원이 찜한 상품을 최신 찜순으로 커서 기반 무한 스크롤 조회한다. 한 번에 25개(5x5). 첫 요청은 `cursor` 없이 호출하고, 이후에는 응답의 `nextCursor`를 `cursor`로 전달한다. 응답은 `content`(`ProductCardResponseDto` 목록), `size`, `hasNext`, `nextCursor`이며 `hasNext`가 `false`이면 `nextCursor`는 `null`이다. 상품 카드 썸네일은 `mediaUrl`(`MEDIA_BASE_URL` + `fileName`), `fileName`(S3 object key), `fileSize`, `fileType`을 포함한다. `cursor`가 36자가 아니거나 해당 회원의 찜에 없는 상품 UUID이면 400(4013)이다 |

- 메인페이지 목록은 후보가 25개 또는 5개 미만이어도 에러 없이 있는 만큼만 반환한다.
- `ProductCardResponseDto`를 쓰는 목록 API(메인/전체/카테고리/검색/유저페이지/찜)는 썸네일에 `mediaUrl`·`fileName`·`fileSize`·`fileType`을 포함한다.
- 유저 판매중/판매완료 조회는 같은 `ProductUserPage*` 구조와 `ProductCardResponseDto`를 재사용하며, 판매 상태(`ON_SALE` / `SOLD`)만 다르다.
- 찜한 상품 목록 조회는 `ProductWishList*` 구조와 `ProductCardResponseDto`를 사용한다.
- 시세 조회는 아직 미구현이다.

## 인증

게이트웨이가 로그인한 회원 UUID를 `X-Internal-Token`(내부 JWT)으로 서명해 전달하고, 상품 서비스의 `LoginMember`가 요청 헤더와 토큰을 검증한다.

| 헤더 | 설명 |
| :--- | :--- |
| `X-Member-UUID` | 요청하는 회원 UUID |
| `X-Internal-Token` | 게이트웨이가 서명한 내부 JWT. `sub`에 로그인 회원 UUID가 들어 있다 |

### 인증이 필요한 API

| 메소드 | URI | 추가 검증 |
| :--- | :--- | :--- |
| POST | `/api/v1/products` | `X-Member-UUID` = 토큰 `sub` |
| POST | `/api/v1/products/media/temp` | `X-Member-UUID` = 토큰 `sub` |
| DELETE | `/api/v1/products/media/temp/{mediaUuid}` | `X-Member-UUID` = 토큰 `sub` (본인 활성 TEMP만) |
| DELETE | `/api/v1/products/media/temp` | `X-Member-UUID` = 토큰 `sub` (본인 활성 TEMP만) |
| PUT | `/api/v1/products/{productUuid}` | 위 일치 + 해당 상품 판매자만 수정 가능 |
| DELETE | `/api/v1/products/{productUuid}` | 위 일치 + 해당 상품 판매자만 삭제 가능 |
| POST | `/api/v1/products/{productUuid}/wishes` | `X-Member-UUID` = 토큰 `sub` |
| GET | `/api/v1/products/wishes` | `X-Member-UUID` = 토큰 `sub` |

- 두 헤더의 회원 UUID가 다르면 403(4300), `X-Member-UUID`가 없으면 400(4019)이다.
- Spring Security에서는 게이트웨이 통과 후 서비스가 직접 검증하므로 위 POST/PUT/DELETE 및 찜 목록 GET 경로를 permitAll로 둔다. 실제 권한 검사는 `LoginMember`와 판매자 소유권 검증이 담당한다.
- 로컬에서 Gateway 없이 호출할 때는 `GATEWAY_INTERNAL_TOKEN_SECRET`과 같은 시크릿으로 발급한 `X-Internal-Token`을 넣는다. Secret 값은 README에 적지 않는다.

### 인증 없이 호출 가능한 API

아래 조회 API는 로그인 없이 호출할 수 있다. `GET /api/v1/products/wishes`는 조회 API이지만 회원 인증이 필요하므로 위 [인증이 필요한 API](#인증이-필요한-api)를 따른다.

| 메소드 | 경로 예시 |
| :--- | :--- |
| GET | `/api/v1/products`, `/api/v1/products/categories`, `/api/v1/products/categories/*`, `/api/v1/products/main/**`, `/api/v1/products/{productUuid}`, `/api/v1/products/{userUuid}/sell`, `/api/v1/products/{userUuid}/sold` |

Swagger UI 경로(`/swagger-ui/**`, `/v3/api-docs/**`)도 인증 없이 열려 있다.

## 기술 스택

| 영역 | 기술 |
| :--- | :--- |
| 언어 / 프레임워크 | Java 17, Spring Boot 4.0.10 |
| 빌드 | Gradle |
| 데이터베이스 | MySQL, Spring Data JPA |
| 보안 | Spring Security, JWT (jjwt 0.12.6) |
| 서비스 디스커버리 | Spring Cloud Netflix Eureka Client |
| API 문서 | springdoc-openapi (Swagger UI) |
| 기타 | Lombok |
| CI/CD | GitHub Actions, Docker |

## MSA 서비스 구성 및 역할

| 서비스 | 역할 |
| :--- | :--- |
| backend-user | 회원 |
| **backend-product** | **상품 (현재 서비스)** |
| backend-purchase-delivery | 구매 & 배송 |
| backend-chat | 채팅 |
| backend-payment | 결제 |
| backend-settlement | 정산 |
| backend-utility | 알림, 게시판 등 |

전체 구성은 [`docs/project-overview.md`](docs/project-overview.md)를 참고한다.

## 전체 아키텍처

```
[ Frontend ] → [ Gateway ] → [ Eureka ]
                    │
        ┌───────────┼───────────┐
        ▼           ▼           ▼
      user      product     (기타 MSA 서비스)
```

- 클라이언트 요청은 API Gateway를 통해 서비스별 경로로 라우팅된다.
- 상품 서비스 API 경로 접두사는 `/api/v1/products/**`이다.
- 상세 아키텍처와 담당 R&R은 [`docs/project-overview.md`](docs/project-overview.md)를 참고한다.

## 서비스 간 통신 방식

- 다른 MSA 서비스의 DB에 직접 접근하지 않는다.
- 서비스 간 통신은 각 서비스가 제공하는 API로 한다. 요청·응답은 DTO로 전달한다.
- 상품 서비스는 판매자 UUID 등 식별자만 보관하며, 회원 상세는 회원 서비스 API를 통해 조회하는 방식을 전제로 한다.
- 현재 구현된 상품 조회 API는 상품 서비스 단독으로 동작한다.

## Kafka 이벤트 구성

- 현재 상품 서비스에서는 Kafka Producer/Consumer를 사용하지 않는다.
- 결제·알림 등 다른 서비스의 Kafka 활용은 [`docs/project-overview.md`](docs/project-overview.md)를 참고한다.

## 디렉터리 구조

```
backend-product
├── .env.example              # MEDIA_BASE_URL 예시 (실제 .env는 Git 제외)
├── .github/workflows/        # CI/CD (GitHub Actions)
├── Dockerfile                # 상품 서비스 컨테이너 이미지
├── docs/
│   ├── project-overview.md   # 아키텍처 개요
│   ├── feature-spec.md       # 기능 명세서
│   ├── api-spec.md           # API 정의서
│   ├── schema.sql            # DB 스키마 (product_media_temp 포함)
│   ├── dummy-data.sql        # 더미 데이터 (상품 30개)
│   └── dummy-data-user-sell.sql  # 유저 판매중/판매완료 확인용 추가 더미 데이터 (상품 30개)
├── src/main/resources/
│   ├── application.yaml      # 로컬 서버·DB·JPA·Eureka·media.base-url (.env 로드)
│   ├── application-dev.yaml  # 개발(dev) 프로파일 설정
│   └── application-prod.yaml # 운영(prod) 프로파일 설정
└── src/main/java/com/spark/backend_product/
    ├── BackendProductApplication.java
    ├── common/
    │   ├── auth/             # LoginMember (X-Member-UUID, X-Internal-Token 검증)
    │   ├── config/           # SwaggerConfig, SecurityConfig, MediaProperties
    │   ├── entity/           # BaseEntity (createdAt, updatedAt)
    │   └── error/            # 공통 예외 처리
    └── product/
        ├── controller/       # Main/List/Search/Detail/UserPage/Create/Update/Delete
        │                     # MediaTempCreate/MediaTempDelete/Wish/WishList
        ├── service/          # 위 컨트롤러 대응 서비스 + ProductFilterResolver
        │                     # + ProductCardMediaMapper (목록 썸네일 mediaUrl 공통 구성)
        ├── repository/       # 위 기능별 Repository + ProductCategoryRepository
        │                     # + ProductMediaTemp(Create/Delete)Repository
        ├── validation/       # 위 기능별 Validator + ProductManageValidator
        │                     # + ProductMediaTempCreate/DeleteValidator
        ├── dto/
        │   ├── request/      # ProductSortType, ProductManageCreate/UpdateRequestDto
        │   │                 # ProductMediaTempCreateRequestDto
        │   └── response/     # ProductCard/Page, Detail(+Media), UserPage, Manage*
        │                     # MediaTempCreate/Delete/BulkDelete, Wish, WishList 등
        └── entity/           # Product, ProductList, ProductCategory, ProductCount
                              # ProductMedia, ProductMediaTemp, ProductWish
                              # ProductAiRecognition, ProductSoldPrice
            └── custom/       # Status (ON_SALE, RESERVED, SOLD)
                              # MediaFileType (IMAGE, VIDEO)
                              # MediaTempStatus (TEMP, CONFIRMED)
```

### 공통 에러 처리 (`common/error`)

| 클래스 | 역할 |
| :--- | :--- |
| `ErrorCode` | HTTP 상태, 에러 코드, 메시지 정의 |
| `ErrorResponseDto` | 에러 응답 바디 (`timestamp`, `status`, `code`, `message`) |
| `BusinessException` | 비즈니스 예외 |
| `CustomSecurityException` | 보안 관련 예외 |
| `GlobalExceptionHandler` | 예외를 `ErrorCode` 기반 응답으로 변환 |
| `CustomAuthenticationEntryPoint` | 인증 실패(401) 응답 |
| `CustomAccessDeniedHandler` | 권한 없음(403) 응답 |

## 실행 방법 및 환경 설정

### 사전 준비

- JDK 17
- MySQL (로컬 `localhost:3306`, 데이터베이스 `product`)

### 환경 설정

현재 로컬 설정은 `src/main/resources/application.yaml`에 있다. 개발 환경은 `application-dev.yaml`을 사용한다.
`MEDIA_BASE_URL`은 저장소 루트 `.env`로 관리한다. `.env`가 없으면 `.env.example`을 복사한다. `.env`는 Git에 올리지 않는다.
개발·운영 배포 컨테이너에는 GitHub Secrets의 `MEDIA_BASE_URL`을 전달한다. 값이 없으면 기존 컨테이너를 제거하기 전에 배포를 중단한다.

| 항목 | 설정 위치 | 기본값(로컬) |
| :--- | :--- | :--- |
| 서버 포트 | `server.port` | `8080` |
| 애플리케이션 이름 | `spring.application.name` | `backend-product` |
| DB URL | `spring.datasource.url` | `jdbc:mysql://localhost:3306/product?...` |
| DB 사용자/비밀번호 | `spring.datasource.username` / `password` | 로컬 개발용 값 |
| JPA DDL | `spring.jpa.hibernate.ddl-auto` | `update` |
| Eureka | `eureka.client.service-url.defaultZone` | `http://localhost:8761/eureka/` |
| 미디어 베이스 URL | `.env` `MEDIA_BASE_URL` → `media.base-url` | `http://localhost:9000` (예시) |

- 비밀번호, JWT Secret, API Key 등 Secret은 README와 소스에 올리지 않는다.
- `mediaUrl`은 `MEDIA_BASE_URL` + `fileName`(S3 object key)으로 구성한다. `MediaProperties`가 `media.base-url`을 주입받는다.
- DB·Eureka 등 그 외 로컬/개발 값은 현재 `application.yaml`, `application-dev.yaml`을 사용한다.

### 실행

```bash
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

- 서버 포트: `8080`
- 테이블은 `spring.jpa.hibernate.ddl-auto: update` 설정으로 서버를 처음 실행할 때 자동 생성된다.

### 빌드 및 테스트

```bash
./gradlew build
```

## 더미 데이터 세팅 및 주입 방법

메인페이지 목록 등 조회 API를 확인하기 위한 더미 데이터는 `docs/dummy-data.sql`이다.

### 포함 데이터

| 테이블 | 내용 |
| :--- | :--- |
| `product_category` | 1차 카테고리 6개 (피규어/프라모델, TCG, 레고, 아트토이, 인형, 스퀴시/피젯토이)와 각 1차 하위의 2차 카테고리(국가) 7개씩 42개 (일본, 중국, 대만, 미국, 덴마크, 체코, 독일). 이미 있으면 넣지 않는다. |
| `product` / `product_list` | 상품 30개. 판매중 / 예약중 / 판매완료가 섞여 있다. 각 상품은 2차 카테고리(국가)에 연결된다. |
| `product_media` | 상품별 대표 이미지(썸네일) |
| `product_wish` | 회원별 찜 |
| `product_count` | 찜 수(`product_wish` 개수와 일치)와 조회수 |

- 상품 UUID는 `dddddddd-0000-4000-a000-` + 12자리 번호로 고정되어 있다.
- 2차 카테고리 UUID는 `cccccccc-0000-4000-a000-` + 12자리 번호(1차 순번 × 100 + 국가 순번)로 고정되어 있다.
- 이미 이전 버전 더미 데이터를 넣었다면 아래 "재실행"의 삭제 쿼리를 실행한 뒤 스크립트를 다시 실행한다. 그래야 상품이 2차 카테고리에 연결된다.
- 판매 회원 UUID는 스크립트 안에 고정되어 있다. 회원 서비스의 데이터와 연결하지 않는다.
- `status` 값은 `Status` Enum 이름(`ON_SALE`, `RESERVED`, `SOLD`)과 같아야 한다.

### 주입 순서

1. MySQL을 실행하고 `product` 데이터베이스를 만든다.

    ```sql
    CREATE DATABASE IF NOT EXISTS product DEFAULT CHARACTER SET utf8mb4;
    ```

2. 서버를 한 번 실행해 테이블을 생성한 뒤 종료한다. (`./gradlew bootRun`)
3. 더미 데이터 스크립트를 실행한다.

    ```bash
    mysql -u <DB_USERNAME> -p --default-character-set=utf8mb4 < docs/dummy-data.sql
    ```

    MySQL Workbench에서는 `docs/dummy-data.sql`을 열어 전체 실행한다. 스크립트 상단에 `USE product;`가 있으므로 스키마를 따로 선택하지 않아도 된다.

4. 서버를 실행하고 `GET /api/v1/products/main/new`, `GET /api/v1/products/main/popular`, `GET /api/v1/products/{productUuid}`로 확인한다. 상세 조회 예시는 `GET /api/v1/products/dddddddd-0000-4000-a000-000000000001`이다.
5. 찜 관련 API는 Authorize에 회원 헤더를 설정한 뒤 확인한다.
   - 찜 토글: `POST /api/v1/products/dddddddd-0000-4000-a000-000000000001/wishes`
   - 찜 목록: `GET /api/v1/products/wishes` (더미 기준 회원1 `a304f8d0-eb2a-11f1-984c-b687d306fb7b`에 찜 데이터가 있다)

### 유저 판매중/판매완료 상품 확인용 추가 더미 데이터

`docs/dummy-data-user-sell.sql`은 `docs/dummy-data.sql`을 넣은 뒤 실행하는 추가 스크립트이다.

- 1번 회원(`a304f8d0-eb2a-11f1-984c-b687d306fb7b`)이 판매하는 상품 30개(번호 31~60)를 추가한다. 판매중 26개, 예약중 2개, 판매완료 2개이며, 기존 판매중 3개를 더해 판매중 상품이 29개가 된다. 판매중 조회는 25개 + 4개로 나눠 조회된다.
- 등록 시각을 2개씩 같은 값으로 넣어 등록 시각이 같을 때의 정렬도 확인할 수 있다.
- 스크립트 상단에 31~60번 상품만 지우는 쿼리가 있어 다시 실행해도 중복되지 않는다.
- 판매중 확인: `GET /api/v1/products/a304f8d0-eb2a-11f1-984c-b687d306fb7b/sell`로 25개와 `nextCursor`를 받고, 그 값을 `cursor`로 전달해 나머지 4개를 받는다.
- 판매완료 확인: `GET /api/v1/products/a304f8d0-eb2a-11f1-984c-b687d306fb7b/sold`로 판매완료(`SOLD`) 상품만 조회한다. 기본 더미와 추가 더미의 판매완료 상품이 함께 반환된다.

### 재실행

스크립트는 상품 데이터를 중복 검사하지 않으므로 다시 넣으려면 먼저 기존 더미 데이터를 지운다. 카테고리는 지우지 않는다.

```sql
USE product;

DELETE FROM product_wish  WHERE product_uuid LIKE 'dddddddd-0000-4000-a000-%';
DELETE FROM product_count WHERE product_uuid LIKE 'dddddddd-0000-4000-a000-%';
DELETE FROM product_media WHERE product_uuid LIKE 'dddddddd-0000-4000-a000-%';
DELETE FROM product_list  WHERE product_uuid LIKE 'dddddddd-0000-4000-a000-%';
DELETE FROM product       WHERE product_uuid LIKE 'dddddddd-0000-4000-a000-%';
```

## Swagger (API 문서)

springdoc-openapi를 사용하며, 설정은 `SwaggerConfig`에 있다. `SecurityConfig`에서 Swagger 경로(`/swagger-ui/**`, `/v3/api-docs/**`)는 인증 없이 열려 있다.

| 구분 | URL |
| :--- | :--- |
| 로컬 Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| 로컬 OpenAPI JSON | `http://localhost:8080/v3/api-docs` |

- 로컬 포트는 `application.yaml`의 `server.port`(`8080`) 기준이다.
- 배포(AWS EC2)에서는 컨테이너를 Docker 네트워크 `spharos` 안에서만 실행하고 포트를 외부에 직접 열지 않는다. 배포 환경의 Swagger 외부 접속 주소는 아직 정해지지 않았다.
- 상품 등록/수정/삭제, TEMP 미디어 저장·삭제, 찜 등록·취소, 찜 목록 조회 등 인증이 필요한 API는 Swagger UI 우측 상단 **Authorize**에서 `X-Member-UUID`와 `X-Internal-Token`을 설정한 뒤 호출한다.
- `X-Member-UUID`는 `X-Internal-Token`의 `sub`와 같아야 한다. 자세한 규칙은 위 [인증](#인증) 섹션을 참고한다.

## 협업 및 Git 브랜치 전략

- 브랜치는 `main`(배포) / `develop` / `feature` 로 구성한다.
- 작업 브랜치 이름은 `feature/{이슈번호}-{작업내용}` 형식이다. 예: `feature/1-init`
- 이슈를 먼저 생성한 뒤 `develop`에서 브랜치를 만들고, 작업 완료 후 `develop`으로 PR을 요청한다.
- 커밋 메시지는 `타입: 요약` 형식이다. 예: `feat: add error handling`
