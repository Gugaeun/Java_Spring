-- =====================================================================
-- MySQL을 직접 설치한 경우 한 번만 실행하세요 (root 계정으로 접속해서 실행)
-- Docker(docker-compose.yml)를 쓰면 이 파일은 실행하지 않아도 돼요.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS moneyflow
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'moneyflow'@'localhost' IDENTIFIED BY 'moneyflow1234';
GRANT ALL PRIVILEGES ON moneyflow.* TO 'moneyflow'@'localhost';
FLUSH PRIVILEGES;

-- 테이블은 서버를 실행하면 schema.sql 이 자동으로 만들어요.
