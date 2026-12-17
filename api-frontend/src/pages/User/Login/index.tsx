import { TOKEN_KEY } from '@/constants';
import { userLogin } from '@/services/user';
import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { LoginForm, ProFormText } from '@ant-design/pro-components';
import { history, Link, useModel } from '@umijs/max';
import { message, Typography } from 'antd';
import React from 'react';
import styles from './index.less';

const LoginPage: React.FC = () => {
  const { setInitialState } = useModel('@@initialState');

  const handleSubmit = async (values: API.UserLoginRequest) => {
    const res = await userLogin(values);
    const user = res?.data;
    if (!user?.token) {
      message.error('登录响应异常，未返回 token');
      return false;
    }
    localStorage.setItem(TOKEN_KEY, user.token);
    await setInitialState((s) => ({
      ...s,
      currentUser: user,
    }));
    message.success('登录成功');
    // replace 避免返回键回到登录页；延后一拍确保 initialState 已写入
    history.replace('/dashboard');
    return true;
  };

  return (
    <div className={styles.container}>
      <div className={styles.panel}>
        <Typography.Title level={2} className={styles.title}>
          API 开放平台
        </Typography.Title>
        <Typography.Paragraph type="secondary" className={styles.desc}>
          管理应用密钥、接口目录与调用额度
        </Typography.Paragraph>
        <LoginForm
          onFinish={async (values) => {
            return await handleSubmit(values as API.UserLoginRequest);
          }}
        >
          <ProFormText
            name="userAccount"
            fieldProps={{ size: 'large', prefix: <UserOutlined /> }}
            placeholder="账号（至少 4 位）"
            rules={[{ required: true, message: '请输入账号' }]}
          />
          <ProFormText.Password
            name="userPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="密码（至少 8 位）"
            rules={[{ required: true, message: '请输入密码' }]}
          />
        </LoginForm>
        <div className={styles.footer}>
          还没有账号？<Link to="/user/register">去注册</Link>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
