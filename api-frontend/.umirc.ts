import { defineConfig } from '@umijs/max';

export default defineConfig({
  antd: {},
  access: {},
  model: {},
  initialState: {},
  request: {},
  layout: {
    title: 'API 开放平台',
  },
  proxy: {
    '/api': {
      target: 'http://127.0.0.1:8080',
      changeOrigin: true,
    },
  },
  routes: [
    { path: '/', redirect: '/dashboard' },
    {
      path: '/user',
      layout: false,
      routes: [
        { path: '/user/login', name: '登录', component: './User/Login' },
        { path: '/user/register', name: '注册', component: './User/Register' },
      ],
    },
    {
      name: '控制台',
      path: '/dashboard',
      icon: 'DashboardOutlined',
      component: './Dashboard',
    },
    {
      name: '我的应用',
      path: '/app',
      icon: 'AppstoreOutlined',
      component: './App',
    },
    {
      name: '接口目录',
      path: '/interface',
      icon: 'ApiOutlined',
      component: './Interface',
    },
    {
      name: '调用额度',
      path: '/quota',
      icon: 'AccountBookOutlined',
      component: './Quota',
      access: 'canSeeQuota',
    },
  ],
  npmClient: 'npm',
});
