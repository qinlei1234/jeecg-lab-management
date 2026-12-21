<template>
  <div class="lab-dashboard p-2">
    <!-- ============ 概览指标卡 ============ -->
    <a-row :gutter="[12, 12]">
      <a-col :xs="12" :sm="8" :md="6" :lg="3" v-for="card in cards" :key="card.title">
        <a-card size="small" :bordered="false" class="stat-card">
          <div class="stat-title">{{ card.title }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-suffix">{{ card.suffix }}</div>
        </a-card>
      </a-col>
    </a-row>

    <!-- ============ 图表区（第一行） ============ -->
    <a-row :gutter="[12, 12]" class="mt-3">
      <a-col :xs="24" :lg="12">
        <a-card size="small" title="近 30 天预约趋势" :bordered="false">
          <div ref="trendRef" style="height: 300px"></div>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="12">
        <a-card size="small" title="实验室使用率（近 30 天，按预约时长 / 开放时长）" :bordered="false">
          <div ref="usageRef" style="height: 300px"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- ============ 图表区（第二行） ============ -->
    <a-row :gutter="[12, 12]" class="mt-3">
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="预约单状态分布" :bordered="false">
          <div ref="bookingStatusRef" style="height: 280px"></div>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="设备状态分布" :bordered="false">
          <div ref="deviceStatusRef" style="height: 280px"></div>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="隐患等级分布" :bordered="false">
          <div ref="hazardLevelRef" style="height: 280px"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- ============ 图表区（第三行） ============ -->
    <a-row :gutter="[12, 12]" class="mt-3">
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="设备类型分布（台）" :bordered="false">
          <div ref="deviceTypeRef" style="height: 280px"></div>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="隐患整改状态分布" :bordered="false">
          <div ref="hazardStatusRef" style="height: 280px"></div>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="8">
        <a-card size="small" title="设备借用次数排行 TOP8" :bordered="false">
          <div ref="borrowRankRef" style="height: 280px"></div>
        </a-card>
      </a-col>
    </a-row>

    <!-- ============ 明细区 ============ -->
    <a-row :gutter="[12, 12]" class="mt-3">
      <a-col :xs="24" :lg="14">
        <a-card size="small" :bordered="false">
          <template #title>
            综合预警清单
            <a-tag color="red" class="ml-2">{{ warnings.length }}</a-tag>
          </template>
          <template #extra>
            <a @click="loadData">刷新</a>
          </template>
          <a-table
            :dataSource="warnings"
            :columns="warningColumns"
            :pagination="{ pageSize: 6, size: 'small' }"
            size="small"
            rowKey="detail"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.dataIndex === 'level'">
                <a-tag :color="record.level === '高' ? 'red' : record.level === '中' ? 'orange' : 'blue'">{{ record.level }}</a-tag>
              </template>
            </template>
          </a-table>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="10">
        <a-card size="small" title="闲置设备识别（状态正常但从未被借用，按资产原值排序）" :bordered="false">
          <a-table
            :dataSource="idleDevices"
            :columns="idleColumns"
            :pagination="{ pageSize: 6, size: 'small' }"
            size="small"
            rowKey="id"
          />
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script lang="ts" setup>
  import { ref, onMounted, nextTick, computed } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { getDashboardData } from './dashboard.api';

  /** 与后端字典 lab_booking_status / lab_device_status / lab_device_type / lab_hazard_level / lab_hazard_status 保持一致 */
  const BOOKING_STATUS: Record<string, string> = { '0': '待审核', '1': '已通过', '2': '已驳回', '3': '已取消', '4': '已完成' };
  const DEVICE_STATUS: Record<string, string> = { '1': '正常', '2': '维修中', '3': '已报废' };
  const DEVICE_TYPE: Record<string, string> = { '1': '服务器', '2': '计算机终端', '3': '网络设备', '4': '实验仪器' };
  const HAZARD_LEVEL: Record<string, string> = { '1': '一般', '2': '较大', '3': '重大' };
  const HAZARD_STATUS: Record<string, string> = { '1': '待整改', '2': '整改中', '3': '待复查', '4': '已销号' };

  const overview = ref<any>({});
  const warnings = ref<any[]>([]);
  const idleDevices = ref<any[]>([]);

  const warningColumns = [
    { title: '类型', dataIndex: 'type', width: 90 },
    { title: '级别', dataIndex: 'level', width: 70 },
    { title: '说明', dataIndex: 'detail', ellipsis: true },
  ];
  const idleColumns = [
    { title: '设备名称', dataIndex: 'deviceName', width: 160, ellipsis: true },
    { title: '所属实验室', dataIndex: 'roomName', width: 150, ellipsis: true },
    { title: '原值(元)', dataIndex: 'price', width: 100 },
  ];

  // ---------------- 图表实例 ----------------
  const trendRef = ref<HTMLDivElement | null>(null);
  const usageRef = ref<HTMLDivElement | null>(null);
  const bookingStatusRef = ref<HTMLDivElement | null>(null);
  const deviceStatusRef = ref<HTMLDivElement | null>(null);
  const deviceTypeRef = ref<HTMLDivElement | null>(null);
  const hazardLevelRef = ref<HTMLDivElement | null>(null);
  const hazardStatusRef = ref<HTMLDivElement | null>(null);
  const borrowRankRef = ref<HTMLDivElement | null>(null);

  const trendChart = useECharts(trendRef as any);
  const usageChart = useECharts(usageRef as any);
  const bookingStatusChart = useECharts(bookingStatusRef as any);
  const deviceStatusChart = useECharts(deviceStatusRef as any);
  const deviceTypeChart = useECharts(deviceTypeRef as any);
  const hazardLevelChart = useECharts(hazardLevelRef as any);
  const hazardStatusChart = useECharts(hazardStatusRef as any);
  const borrowRankChart = useECharts(borrowRankRef as any);

  // ---------------- 指标卡 ----------------
  const cards = computed(() => {
    const o = overview.value || {};
    const wan = o.deviceValue ? (Number(o.deviceValue) / 10000).toFixed(1) : '0.0';
    return [
      { title: '在用实验室', value: o.roomCount ?? 0, suffix: '间', color: '#1890ff' },
      { title: '设备总数', value: o.deviceCount ?? 0, suffix: `台 / 资产 ${wan} 万元`, color: '#722ed1' },
      { title: '近 30 天预约', value: o.bookingRecent ?? 0, suffix: `待审核 ${o.bookingPending ?? 0} 单`, color: '#13c2c2' },
      { title: '平均使用率', value: `${o.avgUsageRate ?? 0}%`, suffix: `${o.roomUsageCount ?? 0} 间实验室`, color: '#52c41a' },
      { title: '借用中设备', value: o.borrowActive ?? 0, suffix: `逾期 ${o.borrowOverdue ?? 0} 台`, color: o.borrowOverdue > 0 ? '#f5222d' : '#52c41a' },
      { title: '未销号隐患', value: o.hazardPending ?? 0, suffix: `重大 ${o.hazardMajor ?? 0} 项`, color: o.hazardMajor > 0 ? '#f5222d' : '#faad14' },
      { title: '有效准入资格', value: o.accessValid ?? 0, suffix: '人次', color: '#2f54eb' },
      { title: '预警总数', value: o.warningCount ?? 0, suffix: `低库存耗材 ${o.lowStockCount ?? 0} 种`, color: '#fa541c' },
    ];
  });

  // ---------------- 数据加载 ----------------
  async function loadData() {
    const data = await getDashboardData();
    if (!data) {
      return;
    }
    overview.value = data.overview || {};
    warnings.value = data.warnings || [];
    idleDevices.value = data.idleDevices || [];
    await nextTick();
    renderCharts(data);
  }

  function renderCharts(data: any) {
    // 1. 预约趋势
    const trend = data.bookingTrend || [];
    trendChart.setOptions({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: trend.map((i) => i.label) },
      yAxis: { type: 'value', name: '预约数' },
      series: [
        {
          name: '预约数',
          type: 'line',
          smooth: true,
          areaStyle: {},
          itemStyle: { color: '#1890ff' },
          data: trend.map((i) => Number(i.value)),
        },
      ],
    });

    // 2. 实验室使用率
    const usage = data.roomUsage || [];
    usageChart.setOptions({
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const p = params[0];
          const item = usage[p.dataIndex] || {};
          return `${p.name}<br/>使用率 ${p.value}%<br/>预约 ${item.bookingCount} 次，使用 ${item.usedHours} 小时<br/>可用机时 ${item.availableHours} 小时`;
        },
      },
      grid: { left: 110, right: 50, top: 20, bottom: 30 },
      xAxis: { type: 'value', max: 100, name: '%' },
      yAxis: { type: 'category', data: usage.map((i) => i.roomName) },
      series: [
        {
          name: '使用率',
          type: 'bar',
          barWidth: 18,
          itemStyle: { color: '#52c41a' },
          label: { show: true, position: 'right', formatter: '{c}%' },
          data: usage.map((i) => i.usageRate),
        },
      ],
    });

    // 3. 预约状态分布
    bookingStatusChart.setOptions(pieOption('预约单', data.bookingStatus, BOOKING_STATUS));
    // 4. 设备状态分布
    deviceStatusChart.setOptions(pieOption('设备', data.deviceStatus, DEVICE_STATUS));
    // 5. 隐患等级分布
    hazardLevelChart.setOptions(pieOption('隐患', data.hazardLevel, HAZARD_LEVEL));

    // 6. 设备类型分布
    const deviceType = data.deviceType || [];
    deviceTypeChart.setOptions({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: deviceType.map((i) => DEVICE_TYPE[i.label] || i.label) },
      yAxis: { type: 'value', name: '台' },
      series: [
        {
          name: '数量',
          type: 'bar',
          barWidth: 30,
          itemStyle: { color: '#722ed1' },
          label: { show: true, position: 'top' },
          data: deviceType.map((i) => Number(i.value)),
        },
      ],
    });

    // 7. 隐患整改状态分布
    const hazardStatus = data.hazardStatus || [];
    hazardStatusChart.setOptions({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: hazardStatus.map((i) => HAZARD_STATUS[i.label] || i.label) },
      yAxis: { type: 'value', name: '项' },
      series: [
        {
          name: '隐患数',
          type: 'bar',
          barWidth: 30,
          itemStyle: { color: '#faad14' },
          label: { show: true, position: 'top' },
          data: hazardStatus.map((i) => Number(i.value)),
        },
      ],
    });

    // 8. 设备借用排行
    const rank = (data.borrowRanking || []).slice().reverse();
    borrowRankChart.setOptions({
      tooltip: { trigger: 'axis' },
      grid: { left: 130, right: 40, top: 20, bottom: 30 },
      xAxis: { type: 'value', name: '次' },
      yAxis: { type: 'category', data: rank.map((i) => i.label) },
      series: [
        {
          name: '借用次数',
          type: 'bar',
          barWidth: 16,
          itemStyle: { color: '#13c2c2' },
          label: { show: true, position: 'right' },
          data: rank.map((i) => Number(i.value)),
        },
      ],
    });
  }

  /** 生成饼图配置，label 为后端返回的字典值，需按字典映射为中文 */
  function pieOption(name: string, rows: any[], dict: Record<string, string>) {
    const list = rows || [];
    return {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      series: [
        {
          name: name,
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['50%', '45%'],
          avoidLabelOverlap: true,
          label: { formatter: '{b}\n{c}' },
          data: list.map((i) => ({ name: dict[i.label] || i.label, value: Number(i.value) })),
        },
      ],
    };
  }

  onMounted(() => {
    loadData();
  });
</script>

<style lang="less" scoped>
  .lab-dashboard {
    .stat-card {
      background: #fafafa;
      border-radius: 6px;
      text-align: center;
    }
    .stat-title {
      color: #8c8c8c;
      font-size: 13px;
    }
    .stat-value {
      font-size: 26px;
      font-weight: 600;
      line-height: 1.5;
    }
    .stat-suffix {
      color: #bfbfbf;
      font-size: 12px;
    }
    .mt-3 {
      margin-top: 12px;
    }
  }
</style>
