import { INTERFACE_STATUS } from '@/constants';
import { listApps } from '@/services/app';
import {
  addInterface,
  deleteInterface,
  getInterfaceForAdmin,
  getOnlineInterfaceDoc,
  invokeInterface,
  listAllInterfaces,
  listOnlineInterfaces,
  offlineInterface,
  onlineInterface,
  updateInterface,
} from '@/services/interface';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import {
  ModalForm,
  PageContainer,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import {
  Button,
  Card,
  Drawer,
  Form,
  Input,
  Modal,
  Select,
  Space,
  Tag,
  Typography,
  message,
} from 'antd';
import React, { useEffect, useMemo, useRef, useState } from 'react';

const statusTag = (status?: number) =>
  status === INTERFACE_STATUS.ONLINE ? (
    <Tag color="success">已上线</Tag>
  ) : (
    <Tag>已下线</Tag>
  );

/** 从 requestParams JSON 说明里解析出参数名列表 */
function parseParamKeys(requestParams?: string): string[] {
  if (!requestParams || !requestParams.trim()) {
    return [];
  }
  try {
    const obj = JSON.parse(requestParams);
    if (obj && typeof obj === 'object' && !Array.isArray(obj)) {
      return Object.keys(obj);
    }
  } catch (e) {
    // ignore
  }
  return [];
}

function formatBody(body?: string) {
  if (!body) {
    return '';
  }
  try {
    return JSON.stringify(JSON.parse(body), null, 2);
  } catch (e) {
    return body;
  }
}

const InterfacePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType>();
  const [createOpen, setCreateOpen] = useState(false);
  const [editOpen, setEditOpen] = useState(false);
  const [docOpen, setDocOpen] = useState(false);
  const [debugOpen, setDebugOpen] = useState(false);
  const [current, setCurrent] = useState<API.InterfaceInfoVO>();
  const [doc, setDoc] = useState<API.InterfaceInfoVO>();
  const [debugApi, setDebugApi] = useState<API.InterfaceInfoVO>();
  const [apps, setApps] = useState<API.AppVO[]>([]);
  const [invoking, setInvoking] = useState(false);
  const [invokeResult, setInvokeResult] = useState<API.InterfaceInvokeVO>();
  const [debugForm] = Form.useForm();

  const paramKeys = useMemo(
    () => parseParamKeys(debugApi?.requestParams),
    [debugApi?.requestParams],
  );

  useEffect(() => {
    if (!debugOpen) {
      return;
    }
    listApps().then((res) => {
      setApps(res.data || []);
    });
  }, [debugOpen]);

  const openDoc = async (row: API.InterfaceInfoVO) => {
    const res = access.canAdmin
      ? await getInterfaceForAdmin(row.id!)
      : await getOnlineInterfaceDoc(row.id!);
    setDoc(res.data);
    setDocOpen(true);
  };

  const openDebug = async (row: API.InterfaceInfoVO) => {
    if (row.status !== INTERFACE_STATUS.ONLINE) {
      message.warning('仅已上线接口可调试');
      return;
    }
    let detail = row;
    try {
      const res = access.canAdmin
        ? await getInterfaceForAdmin(row.id!)
        : await getOnlineInterfaceDoc(row.id!);
      if (res.data) {
        detail = res.data;
      }
    } catch (e) {
      // 用列表行数据即可
    }
    setDebugApi(detail);
    setInvokeResult(undefined);
    debugForm.resetFields();
    setDebugOpen(true);
  };

  const handleInvoke = async () => {
    const values = await debugForm.validateFields();
    const params: Record<string, string> = {};
    paramKeys.forEach((key) => {
      const val = values[`param_${key}`];
      if (val !== undefined && val !== null && String(val).trim() !== '') {
        params[key] = String(val).trim();
      }
    });
    setInvoking(true);
    setInvokeResult(undefined);
    try {
      const res = await invokeInterface({
        appId: values.appId,
        interfaceId: debugApi!.id!,
        params,
      });
      // 兼容 BaseResponse 与已解包的 VO
      const payload = (res as API.BaseResponse<API.InterfaceInvokeVO>)?.data ?? (res as API.InterfaceInvokeVO);
      setInvokeResult(payload);
      message.success('调用完成');
    } catch (e: any) {
      setInvokeResult({
        httpStatus: e?.httpStatus,
        body: typeof e === 'string' ? e : JSON.stringify(e, null, 2),
        method: debugApi?.method,
        requestUrl: debugApi?.url,
      });
      message.error(e?.message || '调用失败');
    } finally {
      setInvoking(false);
    }
  };

  const columns: ProColumns<API.InterfaceInfoVO>[] = [
    { title: 'ID', dataIndex: 'id', width: 70 },
    { title: '名称', dataIndex: 'name', width: 140 },
    { title: '描述', dataIndex: 'description', ellipsis: true },
    { title: '方法', dataIndex: 'method', width: 90 },
    { title: '路径', dataIndex: 'url', copyable: true, ellipsis: true },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (_, row) => statusTag(row.status),
    },
    {
      title: '操作',
      valueType: 'option',
      width: access.canAdmin ? 320 : 160,
      render: (_, row) => (
        <Space wrap>
          <a onClick={() => openDoc(row)}>文档</a>
          <a onClick={() => openDebug(row)}>调试</a>
          {access.canAdmin && (
            <>
              <a
                onClick={() => {
                  setCurrent(row);
                  setEditOpen(true);
                }}
              >
                编辑
              </a>
              {row.status === INTERFACE_STATUS.ONLINE ? (
                <a
                  onClick={async () => {
                    await offlineInterface(row.id!);
                    message.success('已下线');
                    actionRef.current?.reload();
                  }}
                >
                  下线
                </a>
              ) : (
                <a
                  onClick={async () => {
                    await onlineInterface(row.id!);
                    message.success('已上线');
                    actionRef.current?.reload();
                  }}
                >
                  上线
                </a>
              )}
              <a
                style={{ color: '#b91c1c' }}
                onClick={() => {
                  Modal.confirm({
                    title: '删除接口？',
                    onOk: async () => {
                      await deleteInterface(row.id!);
                      message.success('已删除');
                      actionRef.current?.reload();
                    },
                  });
                }}
              >
                删除
              </a>
            </>
          )}
        </Space>
      ),
    },
  ];

  return (
    <PageContainer>
      <ProTable<API.InterfaceInfoVO>
        headerTitle={access.canAdmin ? '接口目录（管理员）' : '已上线接口'}
        actionRef={actionRef}
        rowKey="id"
        search={false}
        toolBarRender={() =>
          access.canAdmin
            ? [
                <Button type="primary" key="add" onClick={() => setCreateOpen(true)}>
                  新增接口
                </Button>,
              ]
            : []
        }
        request={async () => {
          const res = access.canAdmin
            ? await listAllInterfaces()
            : await listOnlineInterfaces();
          return { data: res.data || [], success: true };
        }}
        columns={columns}
      />

      <ModalForm
        title="新增接口"
        open={createOpen}
        modalProps={{ destroyOnClose: true, onCancel: () => setCreateOpen(false) }}
        onFinish={async (values) => {
          await addInterface(values as API.InterfaceInfoAddRequest);
          message.success('已创建（默认下线）');
          setCreateOpen(false);
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormText name="name" label="名称" rules={[{ required: true }]} />
        <ProFormTextArea name="description" label="描述" />
        <ProFormText name="url" label="开放路径" placeholder="/api/open/xxx" rules={[{ required: true }]} />
        <ProFormSelect
          name="method"
          label="请求方法"
          options={['GET', 'POST', 'PUT', 'DELETE'].map((v) => ({ label: v, value: v }))}
          rules={[{ required: true }]}
          initialValue="GET"
        />
        <ProFormTextArea name="requestParams" label="请求参数说明" />
        <ProFormTextArea name="responseParams" label="返回参数说明" />
        <ProFormTextArea name="requestExample" label="请求示例" />
        <ProFormTextArea name="responseExample" label="返回示例" />
      </ModalForm>

      <ModalForm
        title="编辑接口"
        open={editOpen}
        initialValues={current}
        modalProps={{ destroyOnClose: true, onCancel: () => setEditOpen(false) }}
        onFinish={async (values) => {
          await updateInterface({
            ...(values as API.InterfaceInfoUpdateRequest),
            id: current!.id!,
          });
          message.success('已更新');
          setEditOpen(false);
          actionRef.current?.reload();
          return true;
        }}
      >
        <ProFormText name="name" label="名称" rules={[{ required: true }]} />
        <ProFormTextArea name="description" label="描述" />
        <ProFormText name="url" label="开放路径" rules={[{ required: true }]} />
        <ProFormSelect
          name="method"
          label="请求方法"
          options={['GET', 'POST', 'PUT', 'DELETE'].map((v) => ({ label: v, value: v }))}
          rules={[{ required: true }]}
        />
        <ProFormTextArea name="requestParams" label="请求参数说明" />
        <ProFormTextArea name="responseParams" label="返回参数说明" />
        <ProFormTextArea name="requestExample" label="请求示例" />
        <ProFormTextArea name="responseExample" label="返回示例" />
      </ModalForm>

      <Drawer
        title={doc?.name || '接口文档'}
        width={640}
        open={docOpen}
        onClose={() => setDocOpen(false)}
        destroyOnClose
      >
        {doc && (
          <Space direction="vertical" size="middle" style={{ width: '100%' }}>
            <div>{statusTag(doc.status)}</div>
            <Typography.Paragraph>
              <Typography.Text strong>路径：</Typography.Text>
              {doc.method} {doc.url}
            </Typography.Paragraph>
            <Typography.Paragraph>{doc.description}</Typography.Paragraph>
            <Typography.Title level={5}>请求参数</Typography.Title>
            <Typography.Paragraph>
              <pre style={{ whiteSpace: 'pre-wrap', margin: 0 }}>{doc.requestParams || '-'}</pre>
            </Typography.Paragraph>
            <Typography.Title level={5}>返回参数</Typography.Title>
            <Typography.Paragraph>
              <pre style={{ whiteSpace: 'pre-wrap', margin: 0 }}>{doc.responseParams || '-'}</pre>
            </Typography.Paragraph>
            <Typography.Title level={5}>请求示例</Typography.Title>
            <Typography.Paragraph>
              <pre style={{ whiteSpace: 'pre-wrap', margin: 0 }}>{doc.requestExample || '-'}</pre>
            </Typography.Paragraph>
            <Typography.Title level={5}>返回示例</Typography.Title>
            <Typography.Paragraph>
              <pre style={{ whiteSpace: 'pre-wrap', margin: 0 }}>{doc.responseExample || '-'}</pre>
            </Typography.Paragraph>
          </Space>
        )}
      </Drawer>

      <Drawer
        title={`在线调试：${debugApi?.name || ''}`}
        width={640}
        open={debugOpen}
        onClose={() => setDebugOpen(false)}
        destroyOnClose
        extra={
          <Button type="primary" loading={invoking} onClick={handleInvoke}>
            发送请求
          </Button>
        }
      >
        {debugApi && (
          <Space direction="vertical" size="middle" style={{ width: '100%' }}>
            <Typography.Text type="secondary">
              {debugApi.method} {debugApi.url}
              <br />
              只需填写业务参数；accessKey / 签名由后端用所选应用自动完成，并经网关转发。
            </Typography.Text>
            <Form form={debugForm} layout="vertical">
              <Form.Item
                name="appId"
                label="选择应用"
                rules={[{ required: true, message: '请选择应用' }]}
              >
                <Select
                  placeholder="请选择已启用的应用"
                  options={apps
                    .filter((a) => a.status === 1)
                    .map((a) => ({
                      label: `${a.appDesc || '应用'}（${a.accessKey}）`,
                      value: a.id,
                    }))}
                />
              </Form.Item>
              {paramKeys.length === 0 ? (
                <Typography.Text type="secondary">该接口无业务参数，可直接发送。</Typography.Text>
              ) : (
                paramKeys.map((key) => (
                  <Form.Item
                    key={key}
                    name={`param_${key}`}
                    label={key}
                    rules={[{ required: true, message: `请输入 ${key}` }]}
                  >
                    <Input placeholder={`请输入 ${key}`} />
                  </Form.Item>
                ))
              )}
            </Form>

            <Card
              size="small"
              title="响应结果"
              extra={
                invokeResult?.httpStatus != null ? (
                  <Tag color={invokeResult.httpStatus < 400 ? 'success' : 'error'}>
                    HTTP {invokeResult.httpStatus}
                  </Tag>
                ) : null
              }
            >
              {!invokeResult ? (
                <Typography.Text type="secondary">
                  发送请求后，这里会显示网关返回的响应内容。
                </Typography.Text>
              ) : (
                <Space direction="vertical" style={{ width: '100%' }} size="small">
                  <Typography.Text type="secondary" copyable={{ text: invokeResult.requestUrl }}>
                    {invokeResult.method} {invokeResult.requestUrl}
                  </Typography.Text>
                  <pre
                    style={{
                      margin: 0,
                      background: '#0f172a',
                      color: '#e2e8f0',
                      padding: 12,
                      borderRadius: 4,
                      whiteSpace: 'pre-wrap',
                      wordBreak: 'break-word',
                      maxHeight: 420,
                      overflow: 'auto',
                      fontSize: 13,
                      lineHeight: 1.5,
                    }}
                  >
                    {formatBody(invokeResult.body) || '（空响应）'}
                  </pre>
                </Space>
              )}
            </Card>
          </Space>
        )}
      </Drawer>
    </PageContainer>
  );
};

export default InterfacePage;
