use `mysql`;

CREATE DATABASE `iam` CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;

CREATE USER 'iam_agent'@'localhost' IDENTIFIED BY 'iam_certi';
GRANT ALL PRIVILEGES on `iam`.* to 'iam_agent'@'localhost';
FLUSH PRIVILEGES;

CREATE USER 'iam_agent'@'%' IDENTIFIED BY 'iam_certi';
GRANT ALL PRIVILEGES on `iam`.* to 'iam_agent'@'%';
FLUSH PRIVILEGES;


USE `iam`;

DROP TABLE IF EXISTS `user`;
CREATE TABLE IF NOT EXISTS `user` (
    `id` CHAR(32) NOT NULL COMMENT 'id',
    `username` VARCHAR(150) NOT NULL COMMENT '사용자 아이디',
    `password` VARCHAR(150) NOT NULL COMMENT '비밀번호',
    `name` VARCHAR(150) NOT NULL COMMENT '이름',
    `status` ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '상태',
    `password_changed_at` DATETIME NULL COMMENT '비밀번호 변경일시',
    `password_failed_attempts` INT(11) NULL DEFAULT '0' COMMENT '비밀번호 오류 횟수',
    `lock` DATETIME NULL COMMENT '비밀번호 잠금일시',
    `created` DATETIME NOT NULL COMMENT '생성일시',
    `modified` DATETIME NOT NULL COMMENT '변경일시',
    `removed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '삭제여부',
    PRIMARY KEY (`id`)
)
    COMMENT='사용자 테이블'
COLLATE='utf8mb3_general_ci'
;

ALTER TABLE `user`
    ADD COLUMN `salt` VARCHAR(8) NOT NULL COMMENT '비밀번호 암호화 salt' AFTER `password`;

CREATE TABLE `authorization` (
     `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
     `user_id` VARCHAR(200) NOT NULL COMMENT '사용자 식별자(user id)',
     `client_id` VARCHAR(100) NOT NULL COMMENT 'client',
     `access_token` VARCHAR(4000) NOT NULL COMMENT 'JWT',
     `access_issued_at` DATETIME NULL DEFAULT NULL COMMENT 'JWT 발급 일시',
     `access_expired_at` DATETIME NULL DEFAULT NULL COMMENT 'JWT 만료 일시',
     `revoked` TINYINT(1) NOT NULL DEFAULT '0' COMMENT '무효화 여부(로그아웃)',
     `created` DATETIME NOT NULL COMMENT '생성일시',
     `modified` DATETIME NULL DEFAULT NULL COMMENT '변경일시',
     PRIMARY KEY (`id`) USING BTREE
)
    COMMENT='토큰 관리 테이블'
COLLATE='utf8mb3_general_ci'
ENGINE=InnoDB
;
