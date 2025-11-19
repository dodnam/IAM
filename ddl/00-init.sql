use `mysql`;

CREATE DATABASE `iam` CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;

CREATE USER 'iam_agent'@'localhost' IDENTIFIED BY 'iam_certi';
GRANT ALL PRIVILEGES on `iam`.* to 'iam_agent'@'localhost';
FLUSH PRIVILEGES;

CREATE USER 'iam_agent'@'%' IDENTIFIED BY 'iam_certi';
GRANT ALL PRIVILEGES on `iam`.* to 'iam_agent'@'%';
FLUSH PRIVILEGES;


USE `iam`;

DROP TABLE IF EXISTS `t_user`;
CREATE TABLE IF NOT EXISTS `t_user` (
    `uid` CHAR(32) NOT NULL COMMENT 'uid',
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
    PRIMARY KEY (`uid`)
)
    COMMENT='사용자 테이블'
COLLATE='utf8mb3_general_ci'
;
