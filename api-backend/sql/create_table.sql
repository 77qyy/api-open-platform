-- API 开放平台数据库初始化

CREATE DATABASE IF NOT EXISTS api_open_platform
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE api_open_platform;

CREATE TABLE IF NOT EXISTS user
(
    id           BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    userAccount  VARCHAR(256)                           NOT NULL COMMENT '账号',
    userPassword VARCHAR(512)                           NOT NULL COMMENT '密码',
    userName     VARCHAR(256)                           NULL COMMENT '用户昵称',
    userAvatar   VARCHAR(1024)                          NULL COMMENT '用户头像',
    userProfile  VARCHAR(512)                           NULL COMMENT '用户简介',
    userRole     VARCHAR(256) DEFAULT 'user'            NOT NULL COMMENT '用户角色：user/admin/ban',
    createTime   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
        updateTime   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete     TINYINT      DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_userAccount (userAccount)
) COMMENT '用户' COLLATE = utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS app
(
    id          BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    appDesc     VARCHAR(1024)                          NULL COMMENT '应用描述',
    accessKey   VARCHAR(256)                           NOT NULL COMMENT 'accessKey',
    secretKey   VARCHAR(256)                           NOT NULL COMMENT 'secretKey',
    userId      BIGINT                                 NOT NULL COMMENT '创建人 id',
    status      TINYINT      DEFAULT 0                 NOT NULL COMMENT '0-待审核 1-正常 2-禁用',
    createTime  DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime  DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete    TINYINT      DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_accessKey (accessKey),
    INDEX idx_userId (userId)
) COMMENT '应用' COLLATE = utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS interface_info
(
    id               BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    name             VARCHAR(256)                       NOT NULL COMMENT '接口名称',
    description      VARCHAR(1024)                      NULL COMMENT '接口描述',
    url              VARCHAR(512)                       NOT NULL COMMENT '开放路径，如 /api/open/name',
    method           VARCHAR(16)                        NOT NULL COMMENT '请求方法 GET/POST/PUT/DELETE',
    status           TINYINT  DEFAULT 0                 NOT NULL COMMENT '0-下线 1-上线',
    requestParams    TEXT                               NULL COMMENT '请求参数说明（JSON 或文本）',
    responseParams   TEXT                               NULL COMMENT '返回参数说明（JSON 或文本）',
    requestExample   TEXT                               NULL COMMENT '请求示例',
    responseExample  TEXT                               NULL COMMENT '返回示例',
    createTime       DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime       DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete         TINYINT  DEFAULT 0                 NOT NULL COMMENT '是否删除',
    UNIQUE KEY uk_url_method (url, method),
    INDEX idx_status (status)
) COMMENT '接口目录' COLLATE = utf8mb4_unicode_ci;


CREATE TABLE IF NOT EXISTS user_quota
(
    id         BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    userId     BIGINT                                 NOT NULL COMMENT '用户 id',
    totalNum   INT          DEFAULT 100               NOT NULL COMMENT '总额度',
    leftNum    INT          DEFAULT 100               NOT NULL COMMENT '剩余次数',
    createTime DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updateTime DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_userId (userId)
) COMMENT '用户调用额度（全接口共用）' COLLATE = utf8mb4_unicode_ci;