USE api_open_platform;

CREATE TABLE IF NOT EXISTS interface_invoke_stat
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    interfaceUrl  VARCHAR(512) NOT NULL COMMENT '如 /api/open/name',
    method        VARCHAR(16)  NOT NULL COMMENT 'GET/POST...',
    statDate      DATE         NOT NULL COMMENT '统计日期',
    successCount  BIGINT       NOT NULL DEFAULT 0,
    failCount     BIGINT       NOT NULL DEFAULT 0,
    createTime    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updateTime    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_url_method_date (interfaceUrl, method, statDate),
    INDEX idx_statDate (statDate)
    ) COMMENT '接口调用日汇总';