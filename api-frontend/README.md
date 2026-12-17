# API 开放平台前端

基于 `@umijs/max` + Ant Design Pro Components + ECharts，对接网关 `http://127.0.0.1:8080`。

## 启动

```bash
# 需先启动 MySQL / Redis / Nacos、api-backend、api-gateway
npm install
npm run dev
```

默认开发地址见终端输出（一般为 `http://localhost:8000`）。

## 功能页

| 页面 | 说明 |
|------|------|
| 登录 / 注册 | JWT，注册赠送 100 次额度 |
| 控制台 | 额度 / 应用 / 接口统计 + ECharts |
| 我的应用 | 创建、编辑、启用禁用、重置密钥、删除 |
| 接口目录 | 用户看已上线与文档；管理员可增删改上下线 |
| 调用额度 | 剩余次数仪表盘 |

管理员：将库中用户 `userRole` 改为 `admin` 后重新登录。
