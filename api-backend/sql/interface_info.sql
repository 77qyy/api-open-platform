-- 接口目录表（在已有 api_open_platform 库中执行）
-- status: 0-下线 1-上线

USE api_open_platform;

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

-- 种子数据：四个开放接口（默认上线）
INSERT INTO interface_info (name, description, url, method, status,
                            requestParams, responseParams, requestExample, responseExample)
VALUES
('名字问候',
 '根据姓名返回问候语',
 '/api/open/name',
 'GET',
 1,
 '{"name":"string，必填，姓名"}',
 '{"code":"number","message":"string","data":{"name":"string","message":"string"}}',
 'GET /api/open/name?name=张三\nHeaders: accessKey, timestamp, nonce, sign',
 '{"code":0,"message":"ok","data":{"name":"张三","message":"你好，张三！欢迎使用开放平台名字接口。"}}'),

('天气查询',
 '根据城市名返回模拟天气（演示用）',
 '/api/open/weather',
 'GET',
 1,
 '{"city":"string，必填，城市名"}',
 '{"code":"number","message":"string","data":{"city":"string","weather":"string","temperature":"number","unit":"string"}}',
 'GET /api/open/weather?city=杭州\nHeaders: accessKey, timestamp, nonce, sign',
 '{"code":0,"message":"ok","data":{"city":"杭州","weather":"晴","temperature":25,"unit":"℃"}}'),

('IP 归属查询',
 '根据 IPv4 返回模拟归属地（演示用）',
 '/api/open/ip',
 'GET',
 1,
 '{"ip":"string，必填，IPv4 地址"}',
 '{"code":"number","message":"string","data":{"ip":"string","country":"string","province":"string","city":"string","isp":"string"}}',
 'GET /api/open/ip?ip=114.114.114.114\nHeaders: accessKey, timestamp, nonce, sign',
 '{"code":0,"message":"ok","data":{"ip":"114.114.114.114","country":"中国","province":"浙江","city":"杭州市","isp":"电信"}}'),

('每日一言',
 '随机返回一条名言短句，无业务参数',
 '/api/open/quote',
 'GET',
 1,
 '{}',
 '{"code":"number","message":"string","data":{"content":"string","from":"string"}}',
 'GET /api/open/quote\nHeaders: accessKey, timestamp, nonce, sign',
 '{"code":0,"message":"ok","data":{"content":"路虽远，行则将至；事虽难，做则必成。","from":"api-quote"}}');

-- 将某账号设为管理员（按需改账号后执行）：
-- UPDATE user SET userRole = 'admin' WHERE userAccount = '你的账号';
