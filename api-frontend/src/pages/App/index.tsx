import { APP_STATUS } from '@/constants';
import {
  addApp,
  deleteApp,
  listApps,
  offlineApp,
  onlineApp,
  resetAppKey,
  updateApp,
} from '@/services/app';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import {
  ModalForm,
  PageContainer,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { Button, Modal, Space, Tag, Typography, message } from 'antd';
import React, { useRef, useState } from 'react';

const statusTag = (status?: number) => {
  if (status === APP_STATUS.NORMAL) return <Tag color="success">正常</Tag>;
  if (status === APP_STATUS.DISABLED) return <Tag color="warning">禁用</Tag>;
  return <Tag>待审核</Tag>;
};

const AppPage: React.FC = () => {
  const actionRef = useRef<ActionType>();
  const [createOpen, setCreateOpen] = useState(false);
  const [editOpen, setEditOpen] = useState(false);
  const [current, setCurrent] = useState<API.AppVO>();

  const showKeys = (title: string, data?: API.AppCreateVO) => {
    if (!data) return;
    Modal.success({
      title,
      width: 560,
      content: (
        <div>
          <Typography.Paragraph>
            <Typography.Text strong>accessKey：</Typography.Text>
            <Typography.Text copyable>{data.accessKey}</Typography.Text>
          </Typography.Paragraph>
          <Typography.Paragraph>
            <Typography.Text strong>secretKey：</Typography.Text>
            <Typography.Text copyable>{data.secretKey}</Typography.Text>
          </Typography.Paragraph>
          <Typography.Text type="danger">请立即保存 secretKey，列表中不再展示。</Typography.Text>
        </div>
      ),
    });
  };

  const columns: ProColumns<API.AppVO>[] = [
    { title: 'ID', dataIndex: 'id', width: 80 },
    { title: '描述', dataIndex: 'appDesc', ellipsis: true },
    {
      title: 'accessKey',
      dataIndex: 'accessKey',
      copyable: true,
      ellipsis: true,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (_, row) => statusTag(row.status),
    },
    { title: '创建时间', dataIndex: 'createTime', valueType: 'dateTime', width: 180 },
    {
      title: '操作',
      valueType: 'option',
      width: 320,
      render: (_, row) => (
        <Space wrap>
          <a
            onClick={() => {
              setCurrent(row);
              setEditOpen(true);
            }}
          >
            编辑
          </a>
          {row.status === APP_STATUS.NORMAL ? (
            <a
              onClick={async () => {
                await offlineApp(row.id!);
                message.success('已禁用');
                actionRef.current?.reload();
              }}
            >
              禁用
            </a>
          ) : (
            <a
              onClick={async () => {
                await onlineApp(row.id!);
                message.success('已启用');
                actionRef.current?.reload();
              }}
            >
              启用
            </a>
          )}
          <a
            onClick={() => {
              Modal.confirm({
                title: '重置密钥？',
                content: '重置后旧 secretKey 立即失效',
                onOk: async () => {
                  const res = await resetAppKey(row.id!);
                  showKeys('密钥已重置', res.data);
                  actionRef.current?.reload();
                },
              });
            }}
          >
            重置密钥
          </a>
          <a
            style={{ color: '#b91c1c' }}
            onClick={() => {
              Modal.confirm({
                title: '删除应用？',
                onOk: async () => {
                  await deleteApp(row.id!);
                  message.success('已删除');
                  actionRef.current?.reload();
                },
              });
            }}
          >
            删除
          </a>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.AppVO>
        headerTitle="我的应用"
        actionRef={actionRef}
        rowKey="id"
        search={false}
        toolBarRender={() => [
          <Button type="primary" key="add" onClick={() => setCreateOpen(true)}>
            创建应用
          </Button>,
        ]}
        request={async () => {
          const res = await listApps();
          return { data: res.data || [], success: true };
        }}
        columns={columns}
      />

      <ModalForm
        title="创建应用"
        open={createOpen}
        modalProps={{ destroyOnClose: true, onCancel: () => setCreateOpen(false) }}
        onFinish={async (values) => {
          const res = await addApp(values as API.AppAddRequest);
          showKeys('创建成功，请保存密钥', res.data);
          setCreateOpen(false);
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormTextArea
          name="appDesc"
          label="应用描述"
          rules={[{ required: true, message: '请输入描述' }]}
        />
      </ModalForm>

      <ModalForm
        title="编辑应用"
        open={editOpen}
        initialValues={current}
        modalProps={{ destroyOnClose: true, onCancel: () => setEditOpen(false) }}
        onFinish={async (values) => {
          await updateApp({
            id: current!.id!,
            appDesc: (values as API.AppUpdateRequest).appDesc,
          });
          message.success('已更新');
          setEditOpen(false);
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormText name="id" label="ID" disabled />
        <ProFormTextArea
          name="appDesc"
          label="应用描述"
          rules={[{ required: true, message: '请输入描述' }]}
        />
      </ModalForm>
    </PageContainer>
  );
};

export default AppPage;
