-- backend-product 더미 데이터 (상품 30개)
-- 대상 테이블: product_category, product, product_list, product_count, product_media, product_wish
-- 2차 카테고리(국가)는 1차 카테고리마다 7개씩 총 42개이며, product_list.category_uuid에는 2차 카테고리를 연결한다.
-- 2차 카테고리 UUID는 'cccccccc-0000-4000-a000-' + 12자리 번호(1차 순번 * 100 + 국가 순번)로 고정한다.
-- 상품 UUID는 'dddddddd-0000-4000-a000-' + 12자리 번호로 고정한다. (재실행 시 아래 정리 쿼리 사용)
-- status 값은 Status Enum 이름(ON_SALE: 판매중, RESERVED: 예약중, SOLD: 판매완료)과 일치해야 한다.

SET NAMES utf8mb4;

-- 실행 전 대상 스키마 선택 (application.yaml의 DB 이름과 동일)
-- 스키마가 선택되지 않으면 MySQL Workbench에서 Error 1046(No database selected)이 발생한다.
USE product;

-- ------------------------------------------------------------
-- 0. product_category (1차: 물품 종류, 2차: 국가)
-- 같은 category_uuid가 이미 있으면 넣지 않는다. 이 테이블은 재실행 정리 대상에서 제외한다.
-- ------------------------------------------------------------
INSERT INTO product_category
    (parent_id, category_uuid, depth, name, deleted_at, created_at, updated_at)
SELECT
    NULL, c.category_uuid, 1, c.name, NULL, '2026-11-28 14:49:40.000000', '2026-11-28 14:49:40.000000'
FROM (
    SELECT 'f094bdb7-eb3a-11f1-984c-b687d306fb7b' AS category_uuid, '피규어/프라모델' AS name
    UNION ALL SELECT 'f095757e-eb3a-11f1-984c-b687d306fb7b', 'TCG'
    UNION ALL SELECT 'f0957faf-eb3a-11f1-984c-b687d306fb7b', '레고'
    UNION ALL SELECT 'f09582a3-eb3a-11f1-984c-b687d306fb7b', '아트토이'
    UNION ALL SELECT 'f0958315-eb3a-11f1-984c-b687d306fb7b', '인형'
    UNION ALL SELECT 'f0958366-eb3a-11f1-984c-b687d306fb7b', '스퀴시/피젯토이'
) c
WHERE NOT EXISTS (
    SELECT 1 FROM product_category pc WHERE pc.category_uuid = c.category_uuid
);

-- 2차: 국가 (1차 카테고리 6개 x 국가 7개 = 42개)
-- parent_id는 1차 카테고리의 category_uuid로 찾으므로 위 1차 INSERT 이후에 실행해야 한다.
INSERT INTO product_category
    (parent_id, category_uuid, depth, name, deleted_at, created_at, updated_at)
SELECT
    parent.id,
    CONCAT('cccccccc-0000-4000-a000-', LPAD(t.top_no * 100 + n.country_no, 12, '0')),
    2,
    n.name,
    NULL,
    '2026-11-28 14:49:40.000000',
    '2026-11-28 14:49:40.000000'
FROM (
    SELECT 1 AS top_no, 'f094bdb7-eb3a-11f1-984c-b687d306fb7b' AS top_uuid
    UNION ALL SELECT 2, 'f095757e-eb3a-11f1-984c-b687d306fb7b'
    UNION ALL SELECT 3, 'f0957faf-eb3a-11f1-984c-b687d306fb7b'
    UNION ALL SELECT 4, 'f09582a3-eb3a-11f1-984c-b687d306fb7b'
    UNION ALL SELECT 5, 'f0958315-eb3a-11f1-984c-b687d306fb7b'
    UNION ALL SELECT 6, 'f0958366-eb3a-11f1-984c-b687d306fb7b'
) t
CROSS JOIN (
    SELECT 1 AS country_no, '일본' AS name
    UNION ALL SELECT 2, '중국'
    UNION ALL SELECT 3, '대만'
    UNION ALL SELECT 4, '미국'
    UNION ALL SELECT 5, '덴마크'
    UNION ALL SELECT 6, '체코'
    UNION ALL SELECT 7, '독일'
) n
JOIN product_category parent
    ON parent.category_uuid = t.top_uuid
    AND parent.depth = 1
WHERE NOT EXISTS (
    SELECT 1 FROM product_category pc
    WHERE pc.category_uuid = CONCAT('cccccccc-0000-4000-a000-', LPAD(t.top_no * 100 + n.country_no, 12, '0'))
);

-- ------------------------------------------------------------
-- 1. 시드용 임시 테이블 (회원)
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_member_seed;
CREATE TEMPORARY TABLE tmp_member_seed (
    member_no   INT          NOT NULL,
    member_uuid CHAR(36)     NOT NULL
) DEFAULT CHARSET = utf8mb4;

INSERT INTO tmp_member_seed (member_no, member_uuid) VALUES
    (1, 'a304f8d0-eb2a-11f1-984c-b687d306fb7b'), -- figure_user@naver.com 피규어프라모델러
    (2, 'a305c3cf-eb2a-11f1-984c-b687d306fb7b'), -- tcg_trader@gmail.com TCG카드거래
    (3, 'a305c70e-eb2a-11f1-984c-b687d306fb7b'), -- lego_fan@kakao.com 레고수집가
    (4, 'a305c793-eb2a-11f1-984c-b687d306fb7b'), -- arttoy_shop@icloud.com 아트토이컬렉터
    (5, 'a305c802-eb2a-11f1-984c-b687d306fb7b'), -- doll_lover@daum.net 인형모으는사람
    (6, 'a305c863-eb2a-11f1-984c-b687d306fb7b'); -- fidget_toy@hanmail.net 스퀴시피젯매니아

-- ------------------------------------------------------------
-- 2. 시드용 임시 테이블 (상품)
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_product_seed;
CREATE TEMPORARY TABLE tmp_product_seed (
    product_no            INT           NOT NULL,
    seller_no             INT           NOT NULL,
    top_category_name     VARCHAR(80)   NOT NULL,
    title                 VARCHAR(100)  NOT NULL,
    description           TEXT          NOT NULL,
    price                 DECIMAL(12,2) NOT NULL,
    delivery_fee_included TINYINT       NOT NULL,
    status                VARCHAR(20)   NOT NULL,
    thumbnail_file_name   VARCHAR(255)  NOT NULL,
    view_count            BIGINT        NOT NULL
) DEFAULT CHARSET = utf8mb4;

INSERT INTO tmp_product_seed
    (product_no, seller_no, top_category_name, title, description,
     price, delivery_fee_included, status, thumbnail_file_name, view_count)
VALUES
    -- 1번 회원: 피규어/프라모델
    (1, 1, '피규어/프라모델', 'MG 건담 RX-78-2 Ver.3.0 프라모델 미개봉',
        '반다이 MG 1/100 건담 RX-78-2 Ver.3.0 미개봉 새 제품입니다. 박스 모서리에 약간의 눌림이 있습니다.',
        45.00, 1, 'ON_SALE', '/products/figure/mg-rx78-1.jpg', 132),
    (2, 1, '피규어/프라모델', '나루토 질풍전 우즈마키 나루토 스케일 피규어',
        '박스 포함 풀세트이고 진열만 해서 도색 벗겨짐이나 파손 없습니다. 먼지 방지 케이스에 보관했습니다.',
        120.00, 0, 'ON_SALE', '/products/figure/naruto-scale-1.jpg', 87),
    (3, 1, '피규어/프라모델', 'HG 건담 에어리얼 조립 완료품 (도색 X)',
        '한 번 조립한 HG 건담 에어리얼입니다. 먹선과 도색은 하지 않았고 스티커는 전부 붙어 있습니다.',
        28.50, 0, 'RESERVED', '/products/figure/hg-aerial-1.jpg', 64),
    (4, 1, '피규어/프라모델', '핫토이 스타일 아이언맨 마크85 1/6 스케일',
        '미국 정발 1/6 스케일 아이언맨 마크85 피규어입니다. LED 기믹 정상 작동하고 박스 상태 좋습니다.',
        210.00, 1, 'ON_SALE', '/products/figure/ironman-mk85-1.jpg', 201),
    (5, 1, '피규어/프라모델', '원신 종려 1/7 스케일 피규어 개봉품',
        '개봉만 하고 진열한 종려 1/7 스케일 피규어입니다. 구성품 누락 없이 모두 있습니다.',
        85.00, 0, 'SOLD', '/products/figure/genshin-zhongli-1.jpg', 156),

    -- 2번 회원: TCG
    (6, 2, 'TCG', '포켓몬 카드 151 확장팩 박스 일본판 미개봉',
        '일본판 포켓몬 카드 151 확장팩 박스입니다. 슈링크 포장 그대로이며 보관 상태 양호합니다.',
        95.00, 1, 'ON_SALE', '/products/tcg/pokemon-151-box-1.jpg', 178),
    (7, 2, 'TCG', '유희왕 초기 한정 희귀 카드 컬렉션 세트',
        '유희왕 초기 한정 희귀 카드 모음입니다. 슬리브에 개별 보관했고 상태는 사진 참고 부탁드립니다.',
        350.00, 0, 'SOLD', '/products/tcg/yugioh-rare-set-1.jpg', 240),
    (8, 2, 'TCG', '매직 더 개더링 커맨더 마스터즈 프리컨 덱',
        '미국판 매직 더 개더링 커맨더 프리컨 덱입니다. 카드 전부 슬리브에 넣었고 플레이 횟수는 적습니다.',
        180.00, 0, 'ON_SALE', '/products/tcg/mtg-commander-1.jpg', 73),
    (9, 2, 'TCG', '포켓몬 카드 리자몽 PSA10 감정 슬랩',
        'PSA10 등급의 리자몽 카드입니다. 감정 슬랩 케이스 흠집 없고 정식 감정서 번호 확인 가능합니다.',
        1250.00, 1, 'RESERVED', '/products/tcg/charizard-psa10-1.jpg', 310),
    (10, 2, 'TCG', '원피스 카드 게임 부스터 팩 10개입 묶음',
        '일본판 원피스 카드 게임 부스터 팩 10개입 묶음입니다. 미개봉 새 제품이며 낱개 판매는 하지 않습니다.',
        40.00, 0, 'ON_SALE', '/products/tcg/onepiece-booster-1.jpg', 52),

    -- 3번 회원: 레고
    (11, 3, '레고', '레고 테크닉 포르쉐 911 RSR 42096',
        '조립 후 전시만 했던 테크닉 포르쉐 911 RSR입니다. 설명서와 박스가 모두 있고 부품 누락은 없습니다.',
        150.00, 0, 'ON_SALE', '/products/lego/technic-porsche-1.jpg', 119),
    (12, 3, '레고', '레고 스타워즈 밀레니엄 팔콘 75192 미개봉',
        '레고 스타워즈 UCS 밀레니엄 팔콘 미개봉 새 제품입니다. 박스 외관은 깨끗하고 직거래도 가능합니다.',
        780.00, 1, 'RESERVED', '/products/lego/sw-falcon-1.jpg', 289),
    (13, 3, '레고', '레고 시티 경찰서 60316 세트',
        '레고 시티 경찰서 세트이고 미니피규어 전부 포함되어 있습니다. 아이가 몇 번 가지고 놀았습니다.',
        62.00, 0, 'ON_SALE', '/products/lego/city-police-1.jpg', 41),
    (14, 3, '레고', '레고 아이디어 NASA 아폴로 새턴 V 92176',
        'NASA 아폴로 새턴 V 로켓 세트입니다. 조립 후 진열했고 스티커는 모두 깨끗하게 붙어 있습니다.',
        99.00, 0, 'SOLD', '/products/lego/nasa-saturn-1.jpg', 144),
    (15, 3, '레고', '레고 아키텍처 베를린 21027 미개봉',
        '독일 한정 구성으로 구한 레고 아키텍처 베를린 세트입니다. 미개봉이며 박스 보관 상태가 좋습니다.',
        55.00, 0, 'ON_SALE', '/products/lego/arch-berlin-1.jpg', 36),

    -- 4번 회원: 아트토이
    (16, 4, '아트토이', '팝마트 몰리 시리즈 블라인드 박스 개봉품',
        '팝마트 몰리 시리즈 블라인드 박스입니다. 개봉 후 진열만 했고 오리지널 박스와 카드가 함께 있습니다.',
        28.00, 0, 'ON_SALE', '/products/arttoy/molly-series-1.jpg', 95),
    (17, 4, '아트토이', '베어브릭 400% 키스 해링 콜라보 에디션',
        '메디콤토이 베어브릭 400% 키스 해링 콜라보 에디션입니다. 정품 박스와 시리얼 스티커가 있습니다.',
        320.00, 1, 'ON_SALE', '/products/arttoy/bearbrick-haring-1.jpg', 227),
    (18, 4, '아트토이', '팝마트 라부부 시즌2 시크릿 포함 풀세트',
        '라부부 시즌2 풀세트이고 시크릿 모델 포함입니다. 모두 개봉 후 진열했으며 파손은 없습니다.',
        65.00, 0, 'RESERVED', '/products/arttoy/labubu-s2-1.jpg', 262),
    (19, 4, '아트토이', 'KAWS 컴패니언 스몰 오픈 에디션 블랙',
        'KAWS 컴패니언 스몰 사이즈 오픈 에디션 블랙입니다. 정품이며 영수증 사본도 함께 드립니다.',
        540.00, 1, 'ON_SALE', '/products/arttoy/kaws-companion-1.jpg', 305),
    (20, 4, '아트토이', '대만 디자이너 한정판 스카이 몰리 아트토이',
        '대만 아트토이 전시에서 구매한 한정판 스카이 몰리입니다. 넘버링 카드와 박스가 포함됩니다.',
        75.00, 0, 'SOLD', '/products/arttoy/sky-molly-1.jpg', 88),

    -- 5번 회원: 인형
    (21, 5, '인형', '산리오 쿠로미 대형 봉제 인형 50cm',
        '산리오 정품 쿠로미 대형 인형입니다. 반려동물이 없는 집에서 보관했고 택이 그대로 붙어 있습니다.',
        22.00, 0, 'ON_SALE', '/products/doll/kuromi-plush-1.jpg', 77),
    (22, 5, '인형', '스튜디오 지브리 토토로 봉제 인형 중형',
        '일본 지브리 스토어에서 구입한 토토로 봉제 인형입니다. 세탁 없이 깨끗하게 보관했습니다.',
        35.00, 0, 'ON_SALE', '/products/doll/totoro-plush-1.jpg', 109),
    (23, 5, '인형', '슈타이프 오리지널 테디베어 35cm 한정판',
        '독일 슈타이프 정품 테디베어이며 귀에 금속 단추가 달린 한정판입니다. 보증서가 함께 있습니다.',
        120.00, 1, 'RESERVED', '/products/doll/steiff-teddy-1.jpg', 133),
    (24, 5, '인형', '1990년대 빈티지 바비 인형 컬렉터 에디션',
        '1990년대 미국 컬렉터 에디션 바비 인형입니다. 박스 개봉 흔적은 있지만 인형 상태는 좋습니다.',
        88.00, 0, 'ON_SALE', '/products/doll/vintage-barbie-1.jpg', 66),
    (25, 5, '인형', '체코 전통 목각 마리오네트 인형',
        '체코 프라하에서 구입한 전통 목각 마리오네트 인형입니다. 줄 상태 좋고 작동도 자연스럽습니다.',
        48.00, 0, 'SOLD', '/products/doll/czech-marionette-1.jpg', 58),

    -- 6번 회원: 스퀴시/피젯토이
    (26, 6, '스퀴시/피젯토이', '대만 수제 마시멜로 스퀴시 느린 복원',
        '대만 작가가 만든 마시멜로 스퀴시입니다. 말랑하고 천천히 복원되며 사용감이 거의 없습니다.',
        12.00, 0, 'ON_SALE', '/products/squishy/marshmallow-1.jpg', 31),
    (27, 6, '스퀴시/피젯토이', '메탈 피젯 스피너 한정 컬러 에디션',
        '중국 제조 메탈 피젯 스피너 한정 컬러입니다. 베어링 상태 좋고 회전 시간도 깁니다.',
        18.00, 0, 'ON_SALE', '/products/squishy/metal-spinner-1.jpg', 44),
    (28, 6, '스퀴시/피젯토이', '마이멜로디 마스코트 스퀴시 일본 한정',
        '일본 한정으로 나온 마이멜로디 마스코트 스퀴시입니다. 미개봉이고 포장 상태가 깨끗합니다.',
        15.00, 0, 'RESERVED', '/products/squishy/mymelody-1.jpg', 39),
    (29, 6, '스퀴시/피젯토이', '팝잇 대형 레인보우 피젯 세트 3종',
        '미국에서 구입한 대형 레인보우 팝잇 3종 세트입니다. 한 번 개봉했고 사용감은 거의 없습니다.',
        9.50, 0, 'SOLD', '/products/squishy/popit-rainbow-1.jpg', 25),
    (30, 6, '스퀴시/피젯토이', '인피니티 큐브 피젯 장난감 메탈 소재',
        '메탈 소재 인피니티 큐브 피젯 장난감입니다. 접히는 느낌이 부드럽고 흠집이 거의 없습니다.',
        14.00, 0, 'ON_SALE', '/products/squishy/infinity-cube-1.jpg', 48);

-- ------------------------------------------------------------
-- 2-1. 시드용 임시 테이블 (상품별 2차 카테고리: 국가)
-- 상품명, 브랜드, 설명에서 드러나는 국가로 배정한다. 국가를 알 수 없는 상품은 덴마크 등 상품이 적은 국가로 분배했다.
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_product_country_seed;
CREATE TEMPORARY TABLE tmp_product_country_seed (
    product_no   INT         NOT NULL,
    country_name VARCHAR(80) NOT NULL
) DEFAULT CHARSET = utf8mb4;

INSERT INTO tmp_product_country_seed (product_no, country_name) VALUES
    -- 피규어/프라모델
    (1, '일본'),   -- 반다이 MG 건담
    (2, '일본'),   -- 나루토 질풍전
    (3, '일본'),   -- HG 건담 에어리얼
    (4, '미국'),   -- 핫토이 스타일 아이언맨 (미국 정발)
    (5, '중국'),   -- 원신 (호요버스)
    -- TCG
    (6, '일본'),   -- 포켓몬 카드 151 일본판
    (7, '일본'),   -- 유희왕
    (8, '미국'),   -- 매직 더 개더링 (미국판)
    (9, '미국'),   -- PSA10 감정 슬랩 (PSA는 미국 감정사)
    (10, '일본'),  -- 원피스 카드 게임 일본판
    -- 레고
    (11, '독일'),  -- 포르쉐 911 RSR
    (12, '덴마크'), -- 레고 본사 국가, 국가 정보 없음
    (13, '체코'),  -- 국가 정보 없음, 분배
    (14, '미국'),  -- NASA 아폴로 새턴 V
    (15, '독일'),  -- 아키텍처 베를린 (독일 한정 구성)
    -- 아트토이
    (16, '중국'),  -- 팝마트 몰리
    (17, '일본'),  -- 메디콤토이 베어브릭
    (18, '중국'),  -- 팝마트 라부부
    (19, '미국'),  -- KAWS
    (20, '대만'),  -- 대만 디자이너 한정판
    -- 인형
    (21, '일본'),  -- 산리오 쿠로미
    (22, '일본'),  -- 스튜디오 지브리 토토로
    (23, '독일'),  -- 슈타이프 테디베어
    (24, '미국'),  -- 바비 인형 (미국 컬렉터 에디션)
    (25, '체코'),  -- 체코 전통 마리오네트
    -- 스퀴시/피젯토이
    (26, '대만'),  -- 대만 수제 마시멜로 스퀴시
    (27, '중국'),  -- 중국 제조 메탈 피젯 스피너
    (28, '일본'),  -- 마이멜로디 일본 한정
    (29, '미국'),  -- 미국에서 구입한 팝잇
    (30, '덴마크'); -- 국가 정보 없음, 분배

-- ------------------------------------------------------------
-- 3. product
-- 등록 시각은 번호와 무관하게 섞어서 최신 25개 조회 시 일부 상품이 제외되도록 한다. (6시간 간격)
-- ------------------------------------------------------------
INSERT INTO product
    (product_uuid, title, description, price, delivery_fee_included, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    s.title,
    s.description,
    s.price,
    s.delivery_fee_included,
    NULL,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR)
FROM tmp_product_seed s;

-- ------------------------------------------------------------
-- 4. product_list
-- 1차(물품 종류) 카테고리와 그 하위 2차(국가) 카테고리를 이름으로 찾아 2차 카테고리에 연결한다.
-- 위 0번에서 넣은 카테고리와 이름이 일치해야 하며, 일치하지 않으면 행이 만들어지지 않는다.
-- ------------------------------------------------------------
INSERT INTO product_list
    (seller_uuid, category_uuid, product_uuid, status, created_at, updated_at)
SELECT
    m.member_uuid,
    country.category_uuid,
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    s.status,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR)
FROM tmp_product_seed s
JOIN tmp_member_seed m ON m.member_no = s.seller_no
JOIN product_category top
    ON top.depth = 1
    AND top.name = s.top_category_name
    AND top.deleted_at IS NULL
JOIN tmp_product_country_seed pcs ON pcs.product_no = s.product_no
JOIN product_category country
    ON country.depth = 2
    AND country.parent_id = top.id
    AND country.name = pcs.country_name
    AND country.deleted_at IS NULL;

-- ------------------------------------------------------------
-- 5. product_media (대표 이미지 1개 + 추가 이미지 1개 + 일부 동영상)
-- ------------------------------------------------------------
INSERT INTO product_media
    (product_uuid, media_uuid, thumbnailed, sort_order, file_type, file_name, file_size, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    CONCAT('eeeeeeee-0001-4000-a000-', LPAD(s.product_no, 12, '0')),
    1,
    1,
    'IMAGE',
    s.thumbnail_file_name,
    150000 + (s.product_no * 7919) % 400000,
    NULL,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR)
FROM tmp_product_seed s;

INSERT INTO product_media
    (product_uuid, media_uuid, thumbnailed, sort_order, file_type, file_name, file_size, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    CONCAT('eeeeeeee-0002-4000-a000-', LPAD(s.product_no, 12, '0')),
    0,
    2,
    'IMAGE',
    REPLACE(s.thumbnail_file_name, '-1.jpg', '-2.jpg'),
    130000 + (s.product_no * 6007) % 400000,
    NULL,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR)
FROM tmp_product_seed s;

-- 동영상은 5의 배수 번호 상품에만 추가
INSERT INTO product_media
    (product_uuid, media_uuid, thumbnailed, sort_order, file_type, file_name, file_size, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    CONCAT('eeeeeeee-0003-4000-a000-', LPAD(s.product_no, 12, '0')),
    0,
    3,
    'VIDEO',
    REPLACE(s.thumbnail_file_name, '-1.jpg', '-video.mp4'),
    3000000 + (s.product_no * 104729) % 5000000,
    NULL,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR)
FROM tmp_product_seed s
WHERE s.product_no % 5 = 0;

-- ------------------------------------------------------------
-- 6. product_wish (판매자 본인을 제외한 회원이 찜)
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_wish_seed;
CREATE TEMPORARY TABLE tmp_wish_seed (
    product_no INT NOT NULL,
    member_no  INT NOT NULL
) DEFAULT CHARSET = utf8mb4;

INSERT INTO tmp_wish_seed (product_no, member_no) VALUES
    (1, 2), (1, 3), (1, 5),
    (2, 4),
    (3, 2),
    (4, 3), (4, 4), (4, 5), (4, 6),
    (6, 1), (6, 3), (6, 4), (6, 5), (6, 6),
    (7, 1), (7, 3),
    (8, 1),
    (9, 1), (9, 3), (9, 4),
    (10, 5), (10, 6),
    (11, 1), (11, 2),
    (12, 1), (12, 2), (12, 4), (12, 5), (12, 6),
    (13, 6),
    (14, 2), (14, 5),
    (16, 1), (16, 5), (16, 6),
    (17, 1), (17, 2), (17, 3), (17, 5),
    (18, 3),
    (19, 1), (19, 2),
    (20, 6),
    (21, 4), (21, 6),
    (22, 1), (22, 3), (22, 4), (22, 6),
    (23, 2),
    (24, 1), (24, 2),
    (25, 4),
    (26, 5),
    (27, 1), (27, 3),
    (28, 4), (28, 5),
    (29, 2),
    (30, 1), (30, 2), (30, 3), (30, 4), (30, 5);

INSERT INTO product_wish (member_uuid, product_uuid, created_at, updated_at)
SELECT
    m.member_uuid,
    CONCAT('dddddddd-0000-4000-a000-', LPAD(w.product_no, 12, '0')),
    NOW(6),
    NOW(6)
FROM tmp_wish_seed w
JOIN tmp_member_seed m ON m.member_no = w.member_no;

-- ------------------------------------------------------------
-- 7. product_count (찜 수는 product_wish 개수와 일치시킨다)
-- ------------------------------------------------------------
INSERT INTO product_count
    (product_uuid, wish_count, view_count, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    (SELECT COUNT(*) FROM tmp_wish_seed w WHERE w.product_no = s.product_no),
    s.view_count,
    DATE_SUB(NOW(6), INTERVAL ((s.product_no * 7) % 30 + 1) * 6 HOUR),
    NOW(6)
FROM tmp_product_seed s;

DROP TEMPORARY TABLE IF EXISTS tmp_wish_seed;
DROP TEMPORARY TABLE IF EXISTS tmp_product_country_seed;
DROP TEMPORARY TABLE IF EXISTS tmp_product_seed;
DROP TEMPORARY TABLE IF EXISTS tmp_member_seed;