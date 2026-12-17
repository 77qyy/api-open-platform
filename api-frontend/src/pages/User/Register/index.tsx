import { userRegister } from '@/services/user';
import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { LoginForm, ProFormText } from '@ant-design/pro-components';
import { history, Link } from '@umijs/max';
import { message, Typography } from 'antd';
import React from 'react';
import styles from '../Login/index.less';

const RegisterPage: React.FC = () => {
  const handleSubmit = async (values: API.UserRegisterRequest) => {
    await userRegister(values);
    message.success('注册成功，请登录');
    history.push('/user/login');
  };

  return (
    <div className={styles.container}>
      <div className={styles.panel}>
        <Typography.Title level={2} className={styles.title}>
          注册账号
        </Typography.Title>
        <Typography.Paragraph type="secondary" className={styles.desc}>
          注册后自动赠送 100 次全接口共用调用额度
        </Typography.Paragraph>
        <LoginForm
          submitter={{ searchConfig: { submitText: '注册' } }}
          onFinish={async (values) => {
            await handleSubmit(values as API.UserRegisterRequest);
          }}
        >
          <ProFormText
            name="userAccount"
            fieldProps={{ size: 'large', prefix: <UserOutlined /> }}
            placeholder="账号（至少 4 位）"
            rules={[
              { required: true, message: '请输入账号' },
              { min: 4, message: '账号至少 4 位' },
            ]}
          />
          <ProFormText.Password
            name="userPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="密码（至少 8 位）"
            rules={[
              { required: true, message: '请输入密码' },
              { min: 8, message: '密码至少 8 位' },
            ]}
          />
          <ProFormText.Password
            name="checkPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="确认密码"
            rules={[
              { required: true, message: '请确认密码' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('userPassword') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次密码不一致'));
                },
              }),
            ]}
          />
        </LoginForm>
        <div className={styles.footer}>
          已有账号？<Link to="/user/login">去登录</Link>
        </div>
      </div>
    </div>
  );
};

export default RegisterPage;
