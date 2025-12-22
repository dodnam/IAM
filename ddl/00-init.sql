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
    `id` CHAR(32) NOT NULL COMMENT 'id' COLLATE 'utf8mb3_general_ci',
    `user_id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '식별자',
    `username` VARCHAR(150) NOT NULL COMMENT '사용자 아이디' COLLATE 'utf8mb3_general_ci',
    `password` VARCHAR(150) NOT NULL COMMENT '비밀번호' COLLATE 'utf8mb3_general_ci',
    `salt` VARCHAR(8) NOT NULL COMMENT '비밀번호 암호화 salt' COLLATE 'utf8mb3_general_ci',
    `name` VARCHAR(150) NOT NULL COMMENT '이름' COLLATE 'utf8mb3_general_ci',
    `status` ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '상태' COLLATE 'utf8mb3_general_ci',
    `password_changed_at` DATETIME NULL DEFAULT NULL COMMENT '비밀번호 변경일시',
    `password_failed_attempts` INT(11) NULL DEFAULT '0' COMMENT '비밀번호 오류 횟수',
    `lock` DATETIME NULL DEFAULT NULL COMMENT '비밀번호 잠금일시',
    `created` DATETIME NOT NULL COMMENT '생성일시',
    `modified` DATETIME NOT NULL COMMENT '변경일시',
    `removed` TINYINT(1) NOT NULL DEFAULT '0' COMMENT '삭제여부',
    PRIMARY KEY (`user_id`) USING BTREE
)
    COMMENT='사용자 테이블'
COLLATE='utf8mb3_general_ci'
ENGINE=InnoDB
AUTO_INCREMENT=3
;

INSERT INTO `user` (`id`, `user_id`, `username`, `password`, `salt`, `name`, `status`, `password_changed_at`, `password_failed_attempts`, `lock`, `created`, `modified`, `removed`) VALUES ('1', 1, 'zia', '5aaJ3K8pG/Vj6bhfGohqmA==', '1vhFlcxZ', '지아', 'ACTIVE', '2025-11-26 14:26:05', 0, NULL, '2025-11-18 08:54:45', '2025-11-18 08:54:46', 0);


DROP TABLE IF EXISTS `user_access`;
CREATE TABLE IF NOT EXISTS `user_access` (
   `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
   `user_id` INT(11) NOT NULL DEFAULT '0' COMMENT '사용자 식별자(user id)',
   `username` VARCHAR(50) NOT NULL COMMENT '사용자 아이디' COLLATE 'utf8mb3_general_ci',
   `client_id` VARCHAR(100) NOT NULL COMMENT 'client' COLLATE 'utf8mb3_general_ci',
   `user_ip` VARCHAR(100) NULL DEFAULT NULL COMMENT '접속 아이피' COLLATE 'utf8mb3_general_ci',
   `access_token` VARCHAR(4000) NOT NULL COMMENT 'JWT' COLLATE 'utf8mb3_general_ci',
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

DROP TABLE IF EXISTS `app_setting`;
CREATE TABLE IF NOT EXISTS `app_setting` (
   `code` VARCHAR(64) NOT NULL COLLATE 'utf8mb3_general_ci',
   `value` VARCHAR(128) NULL DEFAULT NULL COLLATE 'utf8mb3_general_ci',
   `description` VARCHAR(255) NOT NULL COLLATE 'utf8mb3_general_ci',
   `creator_id` CHAR(32) NOT NULL COLLATE 'utf8mb3_general_ci',
   `created` DATETIME NOT NULL,
   `modifier_id` CHAR(32) NOT NULL COLLATE 'utf8mb3_general_ci',
   `modified` DATETIME NOT NULL,
   PRIMARY KEY (`code`) USING BTREE
)
    COLLATE='utf8mb3_general_ci'
ENGINE=InnoDB
;

-- 2025-12-02
INSERT INTO `app_setting` (`code`, `value`, `description`, `creator_id`, `created`, `modifier_id`, `modified`) VALUES ('ARIA_KEY', '2sMPFQ7hIK34fZoB4vPSHEZqGjDitwuO4Y04gehcUnjnOtQBAuQXMQG2L4yp7oDu', '현재 암호화/복호화 키', '1', '2025-01-09 14:15:47', '1', '2025-01-09 14:15:47');
INSERT INTO `app_setting` (`code`, `value`, `description`, `creator_id`, `created`, `modifier_id`, `modified`) VALUES ('ARIA_KEY_PREV', '2sMPFQ7hIK34fZoB4vPSHEZqGjDitwuO4Y04gehcUnjnOtQBAuQXMQG2L4yp7oDu', '직전 암호화/복호화 키', '1', '2025-01-09 14:15:47', '1', '2025-01-09 14:15:47');

-- 2025-12-02 10:30
ALTER TABLE `user` ADD COLUMN `role` ENUM('SUPER_ADMIN','ADMIN','USER') NOT NULL DEFAULT 'USER' COMMENT '권한' AFTER `name`;

DROP TABLE IF EXISTS `client`;
CREATE TABLE IF NOT EXISTS `client` (
  `code` VARCHAR(50) NOT NULL COMMENT '서비스 코드' COLLATE 'utf8mb3_general_ci',
  `url` VARCHAR(255) NULL DEFAULT NULL COMMENT 'url' COLLATE 'utf8mb3_general_ci',
  `description` VARCHAR(255) NULL DEFAULT NULL COMMENT '설명' COLLATE 'utf8mb3_general_ci',
  `created` DATETIME NOT NULL COMMENT '생성 일시',
  `modified` DATETIME NOT NULL COMMENT '변경 일시',
  PRIMARY KEY (`code`) USING BTREE
)
    COMMENT='내부 서비스'
COLLATE='utf8mb3_general_ci'
ENGINE=InnoDB
;

INSERT INTO `client` (`code`, `url`, `description`, `created`, `modified`) VALUES ('Albatross', 'http://localhost:9200', '알바트로스', '2025-12-02 11:12:19', '2025-12-02 11:12:20');
INSERT INTO `client` (`code`, `url`, `description`, `created`, `modified`) VALUES ('Condor', 'http://localhost:9000', '콘도르', '2025-12-02 11:12:45', '2025-12-02 11:12:46');
INSERT INTO `client` (`code`, `url`, `description`, `created`, `modified`) VALUES ('MMS', 'http://localhost:8080', 'MMS', '2025-12-02 11:13:24', '2025-12-02 11:13:24');

ALTER TABLE `user_access` CHANGE COLUMN `client_id` `client_code` VARCHAR(100) NOT NULL COMMENT 'client' COLLATE 'utf8mb3_general_ci' AFTER `username`;

CREATE TABLE api_access_log (
    id            INT AUTO_INCREMENT PRIMARY KEY comment '식별자',
    user_id       INT NULL comment '유저 식별자',
    method        VARCHAR(10) NOT NULL comment '메소드',
    uri           VARCHAR(255) NOT NULL comment 'uri',
    status        INT NOT NULL comment '상태',
    ip            VARCHAR(45) comment 'ip',
    elapsed_ms    BIGINT comment '응답시간',
    created    DATETIME NOT NULL comment '생성일시'
);