import { TOKEN_KEY } from '@/constants';
import type { RequestConfig } from '@umijs/max';
import { history, message } from '@umijs/max';

const loginPath = '/user/login';

export const requestConfig: RequestConfig = {
  timeout: 15000,
  requestInterceptors: [
    (url, options) => {
      const token = localStorage.getItem(TOKEN_KEY);
      const headers = {
        ...(options.headers || {}),
      } as Record<string, string>;
      if (token) {
        headers.Authorization = `Bearer ${token}`;
      }
      return {
        url,
        options: { ...options, headers },
      };
    },
  ],
  responseInterceptors: [
    (response) => {
      const data = response.data as API.BaseResponse<unknown>;
      if (data && typeof data.code === 'number' && data.code !== 0) {
        if (data.code === 40100) {
          localStorage.removeItem(TOKEN_KEY);
          const { pathname } = history.location;
          if (pathname !== loginPath) {
            history.push(loginPath);
          }
        }
        message.error(data.message || '请求失败');
        return Promise.reject(data);
      }
      return response;
    },
  ],
};
