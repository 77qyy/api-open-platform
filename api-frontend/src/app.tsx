import { TOKEN_KEY } from '@/constants';
import { requestConfig } from '@/requestConfig';
import { getLoginUser } from '@/services/user';
import type { RunTimeLayoutConfig } from '@umijs/max';
import { history, Link } from '@umijs/max';
import { Dropdown } from 'antd';
import React from 'react';

const loginPath = '/user/login';

export type InitialStateType = {
  currentUser?: API.LoginUserVO;
};

export async function getInitialState(): Promise<InitialStateType> {
  const { location } = history;
  if (
    location.pathname === loginPath ||
    location.pathname === '/user/register'
  ) {
    return {};
  }
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token) {
    history.push(loginPath);
    return {};
  }
  try {
    const res = await getLoginUser();
    return { currentUser: res.data };
  } catch (e) {
    localStorage.removeItem(TOKEN_KEY);
    history.push(loginPath);
    return {};
  }
}

export const layout: RunTimeLayoutConfig = ({ initialState, setInitialState }) => {
  const isAdmin = initialState?.currentUser?.userRole === 'admin';
  return {
    logo: 'https://gw.alipayobjects.com/zos/rmsportal/KDpgvguMpGfqaHPjicRK.svg',
    menu: { locale: false },
    avatarProps: {
      src: initialState?.currentUser?.userAvatar,
      title: initialState?.currentUser?.userName || initialState?.currentUser?.userAccount,
      render: (_props, dom) => (
        <Dropdown
          menu={{
            items: [
              ...(!isAdmin
                ? [
                    {
                      key: 'quota',
                      label: <Link to="/quota">调用额度</Link>,
                    },
                  ]
                : []),
              {
                key: 'logout',
                label: '退出登录',
                onClick: () => {
                  localStorage.removeItem(TOKEN_KEY);
                  setInitialState?.({ currentUser: undefined });
                  history.push(loginPath);
                },
              },
            ],
          }}
        >
          {dom}
        </Dropdown>
      ),
    },
    onPageChange: () => {
      const { location } = history;
      const isAuthPage =
        location.pathname === loginPath || location.pathname === '/user/register';
      // 以 token 为准，避免登录后 setInitialState 尚未生效就被踢回登录页
      const hasToken = !!localStorage.getItem(TOKEN_KEY);
      if (!hasToken && !isAuthPage) {
        history.push(loginPath);
      }
    },
  };
};

export const request = requestConfig;
