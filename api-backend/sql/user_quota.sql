-- 用户调用额度表（所有开放接口共用剩余次数）
-- 请在已有 api_open_platform 库中执行

USE api_open_platform;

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

-- 为已有用户补发额度（仅对还没有额度行的用户，可按需执行）
-- INSERT INTO user_quota (userId, totalNum, leftNum)
-- SELECT u.id, 100, 100 FROM user u
-- WHERE u.isDelete = 0
--   AND NOT EXISTS (SELECT 1 FROM user_quota q WHERE q.userId = u.id);
