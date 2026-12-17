import { getUserQuota } from '@/services/user';
import { PageContainer } from '@ant-design/pro-components';
import { useRequest } from '@umijs/max';
import { Card, Col, Progress, Row, Statistic, Typography } from 'antd';
import ReactECharts from 'echarts-for-react';
import React, { useMemo } from 'react';

const QuotaPage: React.FC = () => {
  // @umijs/max 的 useRequest 默认 formatResult: (r) => r?.data，这里拿到的已是 UserQuotaVO
  const { data: quota, loading } = useRequest(getUserQuota);
  const total = quota?.totalNum || 0;
  const left = quota?.leftNum || 0;
  const used = Math.max(total - left, 0);
  const percent = total > 0 ? Math.round((left / total) * 100) : 0;

  const option = useMemo(
    () => ({
      series: [
        {
          type: 'gauge',
          min: 0,
          max: total || 100,
          progress: { show: true, width: 14 },
          axisLine: { lineStyle: { width: 14 } },
          axisTick: { show: false },
          splitLine: { length: 10, lineStyle: { width: 2, color: '#94a3b8' } },
          axisLabel: { distance: 18, color: '#64748b', fontSize: 12 },
          pointer: { itemStyle: { color: '#0e7490' } },
          anchor: { show: true, showAbove: true, size: 16, itemStyle: { borderWidth: 2, borderColor: '#0e7490' } },
          title: { show: true, offsetCenter: [0, '70%'], color: '#64748b' },
          detail: {
            valueAnimation: true,
            formatter: '{value}',
            color: '#0f172a',
            offsetCenter: [0, '40%'],
            fontSize: 28,
          },
          data: [{ value: left, name: '剩余次数' }],
        },
      ],
    }),
    [left, total],
  );

  return (
    <PageContainer header={{ title: '调用额度', subTitle: '所有开放接口共用同一份剩余次数' }}>
      <Row gutter={[16, 16]}>
        <Col xs={24} md={8}>
          <Card loading={loading}>
            <Statistic title="总额度" value={total} />
          </Card>
        </Col>
        <Col xs={24} md={8}>
          <Card loading={loading}>
            <Statistic title="剩余次数" value={left} valueStyle={{ color: '#0f766e' }} />
          </Card>
        </Col>
        <Col xs={24} md={8}>
          <Card loading={loading}>
            <Statistic title="已使用" value={used} />
            <Progress percent={percent} strokeColor="#0e7490" style={{ marginTop: 12 }} format={() => `剩余 ${percent}%`} />
          </Card>
        </Col>
      </Row>
      <Card loading={loading} style={{ marginTop: 16 }}>
        <ReactECharts option={option} style={{ height: 360 }} />
        <Typography.Paragraph type="secondary" style={{ textAlign: 'center', marginBottom: 0 }}>
          开放调用经网关验签成功且上游返回 2xx 后扣减 1 次；支付充值后续可扩展。
        </Typography.Paragraph>
      </Card>
    </PageContainer>
  );
};

export default QuotaPage;
