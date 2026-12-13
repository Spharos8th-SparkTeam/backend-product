-- 유저 판매중 상품 조회(커서 기반 무한 스크롤) 테스트용 추가 더미 데이터 (상품 30개)
-- 선행 조건: dummy-data.sql을 먼저 실행해 카테고리와 기본 상품 30개가 들어 있어야 한다.
-- 대상 판매자: 1번 회원 (a304f8d0-eb2a-11f1-984c-b687d306fb7b, 피규어프라모델러)
-- 상품 UUID는 'dddddddd-0000-4000-a000-' + 12자리 번호(31~60)로 고정한다. 맨 위 정리 쿼리로 재실행할 수 있다.
--
-- 1번 회원의 기존 판매중 상품은 3개(1, 2, 4번)이다.
-- 이번에 추가하는 30개는 판매중 26개, 예약중 2개(40, 50번), 판매완료 2개(45, 55번)이다.
-- 따라서 1번 회원의 판매중 상품은 총 29개이며, 25개 + 4개로 2번에 나눠 조회된다.
-- 예약중, 판매완료 상품은 판매중 조회에서 제외되는지 확인하기 위해 섞었다.
--
-- 등록 시각은 2개씩 같은 값으로 넣어 createdAt이 같을 때 productId로 순서가 정해지는지 확인할 수 있게 했다.

SET NAMES utf8mb4;

USE product;

-- ------------------------------------------------------------
-- 0. 재실행용 정리 (31~60번 상품만 삭제)
-- ------------------------------------------------------------
DELETE FROM product_media
WHERE product_uuid BETWEEN 'dddddddd-0000-4000-a000-000000000031'
    AND 'dddddddd-0000-4000-a000-000000000060';

DELETE FROM product_count
WHERE product_uuid BETWEEN 'dddddddd-0000-4000-a000-000000000031'
    AND 'dddddddd-0000-4000-a000-000000000060';

DELETE FROM product_list
WHERE product_uuid BETWEEN 'dddddddd-0000-4000-a000-000000000031'
    AND 'dddddddd-0000-4000-a000-000000000060';

DELETE FROM product
WHERE product_uuid BETWEEN 'dddddddd-0000-4000-a000-000000000031'
    AND 'dddddddd-0000-4000-a000-000000000060';

-- ------------------------------------------------------------
-- 1. 시드용 임시 테이블 (상품 31~60번)
-- ------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS tmp_user_sell_seed;
CREATE TEMPORARY TABLE tmp_user_sell_seed (
    product_no   INT           NOT NULL,
    title        VARCHAR(100)  NOT NULL,
    description  TEXT          NOT NULL,
    price        DECIMAL(12,2) NOT NULL,
    status       VARCHAR(20)   NOT NULL,
    country_name VARCHAR(80)   NOT NULL,
    created_at   DATETIME(6)   NOT NULL,
    view_count   BIGINT        NOT NULL
) DEFAULT CHARSET = utf8mb4;

INSERT INTO tmp_user_sell_seed
    (product_no, title, description, price, status, country_name, created_at, view_count)
SELECT
    n.product_no,
    CONCAT('무한 스크롤 테스트 피규어 ', LPAD(n.product_no, 2, '0')),
    CONCAT('유저 판매중 상품 조회 무한 스크롤 확인용 더미 상품입니다. 번호: ', n.product_no),
    10.00 + n.product_no,
    CASE
        WHEN n.product_no IN (40, 50) THEN 'RESERVED'
        WHEN n.product_no IN (45, 55) THEN 'SOLD'
        ELSE 'ON_SALE'
    END,
    ELT(n.product_no % 7 + 1, '일본', '중국', '대만', '미국', '덴마크', '체코', '독일'),
    -- 2개씩 같은 시각 (번호가 작을수록 최근, 5시간 간격)
    DATE_SUB(NOW(6), INTERVAL (FLOOR((n.product_no - 31) / 2) * 5 + 1) HOUR),
    n.product_no
FROM (
    SELECT tens.digit * 10 + ones.digit AS product_no
    FROM (SELECT 3 AS digit UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) tens
    CROSS JOIN (
        SELECT 0 AS digit UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
        UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7
        UNION ALL SELECT 8 UNION ALL SELECT 9
    ) ones
) n
WHERE n.product_no BETWEEN 31 AND 60;

-- ------------------------------------------------------------
-- 2. product
-- 번호 순서대로 넣어 product.id도 번호 순서대로 증가하게 한다.
-- ------------------------------------------------------------
INSERT INTO product
    (product_uuid, title, description, price, delivery_fee_included, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    s.title,
    s.description,
    s.price,
    0,
    NULL,
    s.created_at,
    s.created_at
FROM tmp_user_sell_seed s
ORDER BY s.product_no;

-- ------------------------------------------------------------
-- 3. product_list (판매자: 1번 회원, 카테고리: 피규어/프라모델 하위 국가)
-- ------------------------------------------------------------
INSERT INTO product_list
    (seller_uuid, category_uuid, product_uuid, status, created_at, updated_at)
SELECT
    'a304f8d0-eb2a-11f1-984c-b687d306fb7b',
    country.category_uuid,
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    s.status,
    s.created_at,
    s.created_at
FROM tmp_user_sell_seed s
JOIN product_category top
    ON top.depth = 1
    AND top.name = '피규어/프라모델'
    AND top.deleted_at IS NULL
JOIN product_category country
    ON country.depth = 2
    AND country.parent_id = top.id
    AND country.name = s.country_name
    AND country.deleted_at IS NULL
ORDER BY s.product_no;

-- ------------------------------------------------------------
-- 4. product_media (대표 이미지 1개 + 추가 이미지 1개)
-- ------------------------------------------------------------
INSERT INTO product_media
    (product_uuid, media_uuid, thumbnailed, sort_order, file_type, file_name, file_size, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    CONCAT('eeeeeeee-1001-4000-a000-', LPAD(s.product_no, 12, '0')),
    1,
    1,
    'IMAGE',
    CONCAT('/products/figure/scroll-test-', s.product_no, '-1.jpg'),
    150000 + (s.product_no * 7919) % 400000,
    NULL,
    s.created_at,
    s.created_at
FROM tmp_user_sell_seed s;

INSERT INTO product_media
    (product_uuid, media_uuid, thumbnailed, sort_order, file_type, file_name, file_size, deleted_at, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    CONCAT('eeeeeeee-1002-4000-a000-', LPAD(s.product_no, 12, '0')),
    0,
    2,
    'IMAGE',
    CONCAT('/products/figure/scroll-test-', s.product_no, '-2.jpg'),
    130000 + (s.product_no * 6007) % 400000,
    NULL,
    s.created_at,
    s.created_at
FROM tmp_user_sell_seed s;

-- ------------------------------------------------------------
-- 5. product_count (찜 없음)
-- ------------------------------------------------------------
INSERT INTO product_count
    (product_uuid, wish_count, view_count, created_at, updated_at)
SELECT
    CONCAT('dddddddd-0000-4000-a000-', LPAD(s.product_no, 12, '0')),
    0,
    s.view_count,
    s.created_at,
    NOW(6)
FROM tmp_user_sell_seed s;

DROP TEMPORARY TABLE IF EXISTS tmp_user_sell_seed;

-- ------------------------------------------------------------
-- 확인 쿼리 (판매중 29개가 나와야 한다)
-- ------------------------------------------------------------
-- SELECT COUNT(*) FROM product_list
-- WHERE seller_uuid = 'a304f8d0-eb2a-11f1-984c-b687d306fb7b' AND status = 'ON_SALE';
