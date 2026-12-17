import { APP_STATUS, INTERFACE_STATUS } from '@/constants';
import { listApps } from '@/services/app';
import {
  getInvokeStatSummary,
  listAllInterfaces,
  listOnlineInterfaces,
} from '@/services/interface';
import { getUserQuota } from '@/services/user';
import {
  ApiOutlined,
  AppstoreOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  FallOutlined,
  RiseOutlined,
  ThunderboltOutlined,
} from '@ant-design/icons';
import { PageContainer } from '@ant-design/pro-components';
import { useAccess, useModel, useRequest } from '@umijs/max';
import {
  Card,
  Col,
  Empty,
  Progress,
  Row,
  Space,
  Statistic,
  Table,
  Tag,
  Typography,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import ReactECharts from 'echarts-for-react';
import React, { useMemo } from 'react';

type DayPoint = {
  date: string;
  success: number;
  fail: number;
  total: number;
};

type ApiRank = {
  key: string;
  method: string;
  url: string;
  success: number;
  fail: number;
  total: number;
  successRate: number;
};

const pad2 = (n: number) => (n < 10 ? `0${n}` : `${n}`);

const formatDay = (d: Date) =>
  `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;

const toDayKey = (raw?: string) => {
  if (!raw) return '';
  if (/^\d{4}-\d{2}-\d{2}/.test(raw)) {
    return raw.slice(0, 10);
  }
  const d = new Date(raw);
  if (Number.isNaN(d.getTime())) return '';
  return formatDay(d);
};

const recentDays = (days: number) => {
  const list: string[] = [];
  const now = new Date();
  now.setHours(0, 0, 0, 0);
  for (let i = days - 1; i >= 0; i -= 1) {
    const d = new Date(now);
    d.setDate(now.getDate() - i);
    list.push(formatDay(d));
  }
  return list;
};

const rateColor = (rate: number) => {
  if (rate >= 99) return '#0f766e';
  if (rate >= 95) return '#ca8a04';
  return '#b91c1c';
};

const DashboardPage: React.FC = () => {
  const { initialState } = useModel('@@initialState');
  const access = useAccess();
  const isAdmin = !!access.canAdmin;

  const { data: quota, loading: quotaLoading } = useRequest(getUserQuota, {
    ready: !isAdmin,
  });
  const { data: apps = [], loading: appLoading } = useRequest(listApps);
  const { data: interfaces = [], loading: ifaceLoading } = useRequest(() =>
    isAdmin ? listAllInterfaces() : listOnlineInterfaces(),
  );
  const { data: invokeStats = [], loading: statLoading } = useRequest(
    () => getInvokeStatSummary(7),
    { ready: isAdmin },
  );

  const used = (quota?.totalNum || 0) - (quota?.leftNum || 0);
  const onlineCount = interfaces.filter(
    (i) => i.status === INTERFACE_STATUS.ONLINE,
  ).length;
  const offlineCount = interfaces.filter(
    (i) => i.status === INTERFACE_STATUS.OFFLINE,
  ).length;
  const normalApps = apps.filter((a) => a.status === APP_STATUS.NORMAL).length;
  const disabledApps = apps.filter(
    (a) => a.status === APP_STATUS.DISABLED,
  ).length;
  const pendingApps = apps.filter(
    (a) => a.status === APP_STATUS.PENDING,
  ).length;

  const daySeries = useMemo(() => {
    const days = recentDays(7);
    const map = new Map<string, DayPoint>();
    days.forEach((date) => {
      map.set(date, { date, success: 0, fail: 0, total: 0 });
    });
    for (const s of invokeStats) {
      const key = toDayKey(s.statDate);
      if (!key || !map.has(key)) continue;
      const point = map.get(key)!;
      point.success += s.successCount || 0;
      point.fail += s.failCount || 0;
      point.total = point.success + point.fail;
    }
    return days.map((d) => map.get(d)!);
  }, [invokeStats]);

  const apiRanks = useMemo(() => {
    const map = new Map<string, ApiRank>();
    for (const s of invokeStats) {
      const method = (s.method || '').toUpperCase() || '-';
      const url = s.interfaceUrl || '-';
      const key = `${method} ${url}`;
      const prev =
        map.get(key) ||
        ({
          key,
          method,
          url,
          success: 0,
          fail: 0,
          total: 0,
          successRate: 0,
        } as ApiRank);
      prev.success += s.successCount || 0;
      prev.fail += s.failCount || 0;
      prev.total = prev.success + prev.fail;
      prev.successRate =
        prev.total === 0
          ? 0
          : Math.round((prev.success * 10000) / prev.total) / 100;
      map.set(key, prev);
    }
    return Array.from(map.values()).sort((a, b) => b.total - a.total);
  }, [invokeStats]);

  const monitorKpi = useMemo(() => {
    const success = daySeries.reduce((sum, d) => sum + d.success, 0);
    const fail = daySeries.reduce((sum, d) => sum + d.fail, 0);
    const total = success + fail;
    const successRate =
      total === 0 ? 0 : Math.round((success * 10000) / total) / 100;
    const failRate =
      total === 0 ? 0 : Math.round((fail * 10000) / total) / 100;
    const activeApis = apiRanks.length;
    const avgPerDay = Math.round((total / 7) * 10) / 10;
    return {
      success,
      fail,
      total,
      successRate,
      failRate,
      activeApis,
      avgPerDay,
    };
  }, [daySeries, apiRanks]);

  const quotaOption = useMemo(
    () => ({
      title: {
        text: '调用额度使用',
        left: 'center',
        textStyle: { fontSize: 14 },
      },
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['48%', '70%'],
          avoidLabelOverlap: true,
          label: { formatter: '{b}: {c}' },
          data: [
            {
              name: '已用',
              value: Math.max(used, 0),
              itemStyle: { color: '#0e7490' },
            },
            {
              name: '剩余',
              value: quota?.leftNum || 0,
              itemStyle: { color: '#99f6e4' },
            },
          ],
        },
      ],
    }),
    [quota, used],
  );

  const interfaceOption = useMemo(
    () => ({
      title: {
        text: '接口上下线',
        left: 'center',
        textStyle: { fontSize: 14 },
      },
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: '65%',
          label: { formatter: '{b}: {c}' },
          data: [
            {
              name: '已上线',
              value: onlineCount,
              itemStyle: { color: '#0f766e' },
            },
            {
              name: '已下线',
              value: offlineCount,
              itemStyle: { color: '#94a3b8' },
            },
          ],
        },
      ],
    }),
    [onlineCount, offlineCount],
  );

  const appOption = useMemo(
    () => ({
      title: { text: '应用状态', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['正常', '禁用', '待审核'] },
      yAxis: { type: 'value', minInterval: 1 },
      series: [
        {
          type: 'bar',
          barWidth: 36,
          data: [
            { value: normalApps, itemStyle: { color: '#0e7490' } },
            { value: disabledApps, itemStyle: { color: '#b45309' } },
            { value: pendingApps, itemStyle: { color: '#64748b' } },
          ],
        },
      ],
    }),
    [normalApps, disabledApps, pendingApps],
  );

  const trendOption = useMemo(
    () => ({
      color: ['#0e7490', '#dc2626'],
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' },
      },
      legend: {
        data: ['成功', '失败', '成功率'],
        top: 0,
      },
      grid: { left: 48, right: 56, top: 40, bottom: 28 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: daySeries.map((d) => d.date.slice(5)),
        axisLabel: { color: '#64748b' },
      },
      yAxis: [
        {
          type: 'value',
          name: '次数',
          minInterval: 1,
          splitLine: { lineStyle: { type: 'dashed', color: '#e2e8f0' } },
        },
        {
          type: 'value',
          name: '成功率%',
          min: 0,
          max: 100,
          axisLabel: { formatter: '{value}%' },
          splitLine: { show: false },
        },
      ],
      series: [
        {
          name: '成功',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          areaStyle: { color: 'rgba(14,116,144,0.12)' },
          data: daySeries.map((d) => d.success),
        },
        {
          name: '失败',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          areaStyle: { color: 'rgba(220,38,38,0.08)' },
          data: daySeries.map((d) => d.fail),
        },
        {
          name: '成功率',
          type: 'line',
          yAxisIndex: 1,
          smooth: true,
          symbol: 'none',
          lineStyle: { type: 'dashed', width: 2, color: '#16a34a' },
          data: daySeries.map((d) =>
            d.total === 0
              ? null
              : Math.round((d.success * 10000) / d.total) / 100,
          ),
        },
      ],
    }),
    [daySeries],
  );

  const topBarOption = useMemo(() => {
    const top = apiRanks.slice(0, 8).slice().reverse();
    return {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        formatter: (params: any) => {
          const idx = params?.[0]?.dataIndex;
          const item = top[idx];
          if (!item) return '';
          return `${item.method} ${item.url}<br/>总量: ${item.total}<br/>成功: ${item.success}<br/>失败: ${item.fail}<br/>成功率: ${item.successRate}%`;
        },
      },
      grid: { left: 12, right: 48, top: 8, bottom: 8, containLabel: true },
      xAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { type: 'dashed', color: '#e2e8f0' } },
      },
      yAxis: {
        type: 'category',
        data: top.map((i) => {
          const short = i.url.length > 22 ? `${i.url.slice(0, 20)}…` : i.url;
          return `${i.method} ${short}`;
        }),
        axisLabel: { color: '#475569', fontSize: 11 },
      },
      series: [
        {
          name: '成功',
          type: 'bar',
          stack: 'total',
          barWidth: 14,
          itemStyle: { color: '#0e7490' },
          data: top.map((i) => i.success),
        },
        {
          name: '失败',
          type: 'bar',
          stack: 'total',
          barWidth: 14,
          itemStyle: { color: '#f87171', borderRadius: [0, 4, 4, 0] },
          data: top.map((i) => i.fail),
        },
      ],
    };
  }, [apiRanks]);

  const rankColumns: ColumnsType<ApiRank> = [
    {
      title: '排名',
      width: 64,
      render: (_, __, index) => (
        <Tag color={index < 3 ? 'geekblue' : 'default'}>{index + 1}</Tag>
      ),
    },
    {
      title: '接口',
      dataIndex: 'url',
      ellipsis: true,
      render: (_, row) => (
        <Space size={6}>
          <Tag>{row.method}</Tag>
          <Typography.Text code>{row.url}</Typography.Text>
        </Space>
      ),
    },
    {
      title: '调用量',
      dataIndex: 'total',
      width: 100,
      sorter: (a, b) => a.total - b.total,
      defaultSortOrder: 'descend',
    },
    {
      title: '成功',
      dataIndex: 'success',
      width: 90,
    },
    {
      title: '失败',
      dataIndex: 'fail',
      width: 90,
    },
    {
      title: '成功率',
      dataIndex: 'successRate',
      width: 160,
      render: (rate: number) => (
        <Space>
          <Progress
            percent={rate}
            size="small"
            strokeColor={rateColor(rate)}
            style={{ width: 80, margin: 0 }}
          />
          <span style={{ color: rateColor(rate) }}>{rate}%</span>
        </Space>
      ),
    },
  ];

  const displayName =
    initialState?.currentUser?.userName ||
    initialState?.currentUser?.userAccount ||
    '';

  return (
    <PageContainer
      header={{
        title: '控制台',
        subTitle: isAdmin
          ? `管理员 · ${displayName}`
          : `你好，${displayName}`,
      }}
    >
      {isAdmin ? (
        <>
          <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} lg={6}>
              <Card loading={ifaceLoading}>
                <Statistic
                  title="接口总数"
                  value={interfaces.length}
                  prefix={<ApiOutlined />}
                />
                <Typography.Text type="secondary">
                  上线 {onlineCount} · 下线 {offlineCount}
                </Typography.Text>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card loading={appLoading}>
                <Statistic
                  title="应用总数"
                  value={apps.length}
                  prefix={<AppstoreOutlined />}
                />
                <Typography.Text type="secondary">
                  正常 {normalApps} · 禁用 {disabledApps}
                </Typography.Text>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card loading={statLoading}>
                <Statistic
                  title="近7日调用"
                  value={monitorKpi.total}
                  prefix={<ThunderboltOutlined />}
                />
                <Typography.Text type="secondary">
                  日均约 {monitorKpi.avgPerDay} 次
                </Typography.Text>
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card loading={statLoading}>
                <Statistic
                  title="近7日成功率"
                  value={monitorKpi.successRate}
                  suffix="%"
                  valueStyle={{ color: rateColor(monitorKpi.successRate) }}
                />
                <Progress
                  percent={monitorKpi.successRate}
                  showInfo={false}
                  strokeColor={rateColor(monitorKpi.successRate)}
                  style={{ marginTop: 8, marginBottom: 0 }}
                />
              </Card>
            </Col>
          </Row>

          <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
            <Col xs={24} lg={12}>
              <Card loading={ifaceLoading}>
                <ReactECharts option={interfaceOption} style={{ height: 280 }} />
              </Card>
            </Col>
            <Col xs={24} lg={12}>
              <Card loading={appLoading}>
                <ReactECharts option={appOption} style={{ height: 280 }} />
              </Card>
            </Col>
          </Row>
        </>
      ) : (
        <>
          <Row gutter={[16, 16]}>
            <Col xs={24} sm={8}>
              <Card loading={quotaLoading}>
                <Statistic
                  title="剩余调用次数"
                  value={quota?.leftNum ?? '-'}
                  suffix={`/ ${quota?.totalNum ?? '-'}`}
                />
              </Card>
            </Col>
            <Col xs={24} sm={8}>
              <Card loading={appLoading}>
                <Statistic title="我的应用" value={apps.length} />
              </Card>
            </Col>
            <Col xs={24} sm={8}>
              <Card loading={ifaceLoading}>
                <Statistic title="已上线接口" value={interfaces.length} />
              </Card>
            </Col>
          </Row>

          <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
            <Col xs={24} lg={8}>
              <Card loading={quotaLoading}>
                <ReactECharts option={quotaOption} style={{ height: 280 }} />
              </Card>
            </Col>
            <Col xs={24} lg={8}>
              <Card loading={ifaceLoading}>
                <ReactECharts option={interfaceOption} style={{ height: 280 }} />
              </Card>
            </Col>
            <Col xs={24} lg={8}>
              <Card loading={appLoading}>
                <ReactECharts option={appOption} style={{ height: 280 }} />
              </Card>
            </Col>
          </Row>
        </>
      )}

      {isAdmin && (
        <Card
          loading={statLoading}
          style={{ marginTop: 16 }}
          title={
            <Space>
              <ThunderboltOutlined />
              <span>调用监控</span>
              <Tag color="processing">近 7 日</Tag>
            </Space>
          }
          extra={
            <Typography.Text type="secondary">
              活跃接口 {monitorKpi.activeApis}
            </Typography.Text>
          }
        >
          {monitorKpi.total === 0 && !statLoading ? (
            <Empty description="近 7 日暂无调用数据" />
          ) : (
            <>
              <Row gutter={[16, 16]}>
                <Col xs={12} md={6}>
                  <Card
                    size="small"
                    bordered={false}
                    style={{ background: '#f8fafc' }}
                  >
                    <Statistic
                      title="总调用"
                      value={monitorKpi.total}
                      prefix={<RiseOutlined />}
                      valueStyle={{ color: '#0f172a' }}
                    />
                    <Typography.Text type="secondary">
                      覆盖全部开放接口
                    </Typography.Text>
                  </Card>
                </Col>
                <Col xs={12} md={6}>
                  <Card
                    size="small"
                    bordered={false}
                    style={{ background: '#f0fdfa' }}
                  >
                    <Statistic
                      title="成功次数"
                      value={monitorKpi.success}
                      prefix={<CheckCircleOutlined />}
                      valueStyle={{ color: '#0f766e' }}
                    />
                    <Typography.Text type="secondary">
                      占比 {monitorKpi.successRate}%
                    </Typography.Text>
                  </Card>
                </Col>
                <Col xs={12} md={6}>
                  <Card
                    size="small"
                    bordered={false}
                    style={{ background: '#fef2f2' }}
                  >
                    <Statistic
                      title="失败次数"
                      value={monitorKpi.fail}
                      prefix={<CloseCircleOutlined />}
                      valueStyle={{ color: '#b91c1c' }}
                    />
                    <Typography.Text type="secondary">
                      失败率 {monitorKpi.failRate}%
                    </Typography.Text>
                  </Card>
                </Col>
                <Col xs={12} md={6}>
                  <Card
                    size="small"
                    bordered={false}
                    style={{ background: '#f8fafc' }}
                  >
                    <Statistic
                      title="成功率"
                      value={monitorKpi.successRate}
                      suffix="%"
                      prefix={
                        monitorKpi.successRate >= 95 ? (
                          <RiseOutlined />
                        ) : (
                          <FallOutlined />
                        )
                      }
                      valueStyle={{ color: rateColor(monitorKpi.successRate) }}
                    />
                    <Progress
                      percent={monitorKpi.successRate}
                      showInfo={false}
                      strokeColor={rateColor(monitorKpi.successRate)}
                      style={{ marginTop: 8, marginBottom: 0 }}
                    />
                  </Card>
                </Col>
              </Row>

              <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
                <Col xs={24} lg={15}>
                  <Card
                    size="small"
                    title="调用趋势"
                    bordered={false}
                    style={{ background: '#fff', border: '1px solid #e2e8f0' }}
                  >
                    <ReactECharts option={trendOption} style={{ height: 320 }} />
                  </Card>
                </Col>
                <Col xs={24} lg={9}>
                  <Card
                    size="small"
                    title="接口调用 TOP"
                    bordered={false}
                    style={{ background: '#fff', border: '1px solid #e2e8f0' }}
                  >
                    {apiRanks.length === 0 ? (
                      <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
                    ) : (
                      <ReactECharts
                        option={topBarOption}
                        style={{ height: 320 }}
                      />
                    )}
                  </Card>
                </Col>
              </Row>

              <Card
                size="small"
                title="接口明细"
                bordered={false}
                style={{
                  marginTop: 16,
                  background: '#fff',
                  border: '1px solid #e2e8f0',
                }}
              >
                <Table<ApiRank>
                  rowKey="key"
                  size="middle"
                  columns={rankColumns}
                  dataSource={apiRanks}
                  pagination={{ pageSize: 8, hideOnSinglePage: true }}
                />
              </Card>
            </>
          )}
        </Card>
      )}
    </PageContainer>
  );
};

export default DashboardPage;
