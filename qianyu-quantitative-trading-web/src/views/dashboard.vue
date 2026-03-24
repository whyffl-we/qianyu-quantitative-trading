<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in statCards" :key="stat.label">
        <div class="stat-glow" :class="stat.color"></div>
        <div class="stat-content">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value" :class="stat.color">{{ stat.value }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-section">
      <div class="section-header">
        <h2>收益曲线</h2>
        <div class="chart-legend">
          <span class="legend-item">
            <span class="dot cyan"></span> 总资产
          </span>
          <span class="legend-item">
            <span class="dot" :class="profitColor"></span> 盈亏
          </span>
        </div>
      </div>
      <div class="chart-wrapper">
        <div ref="chartRef" class="chart-container"></div>
        <div v-if="historyData.length === 0" class="chart-empty">
          <svg viewBox="0 0 24 24" fill="none">
            <path d="M3 3V21H21" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M7 14L12 9L16 13L21 6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          <span>暂无历史数据</span>
        </div>
      </div>
    </div>

    <!-- 持仓列表 -->
    <div class="positions-section">
      <div class="section-header">
        <h2>持仓明细</h2>
        <el-button type="primary" @click="handleRefresh" :loading="loading">
          <svg viewBox="0 0 24 24" fill="none" class="refresh-icon">
            <path d="M4 4V9H4.58152M19.5 14.5C19.113 16.604 18.1338 18.552 16.6567 20.0973C15.1796 21.6426 13.2612 22.7201 11.1292 23.1905C8.99716 23.6609 6.74671 23.5032 4.69438 22.7391C2.64204 21.975 0.875793 20.6392 0 19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M20 20V15H19.4185M4.58152 20C4.96848 17.896 5.94772 15.948 7.42482 14.4027C8.90191 12.8574 10.8203 11.7799 12.9523 11.3095C15.0843 10.8391 17.3348 10.9968 19.3871 11.7609C21.4395 12.525 23.2057 13.8608 24.0815 15.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          刷新
        </el-button>
      </div>

      <div class="table-wrapper">
        <el-table :data="positions" stripe style="width: 100%" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
          <el-table-column prop="code" label="代码" width="90">
            <template #default="{ row }">
              <span class="stock-code">{{ row.code }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="名称" width="100">
            <template #default="{ row }">
              <span class="stock-name">{{ row.name }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="volume" label="持仓" width="80" align="right">
            <template #default="{ row }">
              <span class="num">{{ row.volume.toLocaleString() }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="costPrice" label="成本" width="80" align="right">
            <template #default="{ row }">
              <span class="num">{{ row.costPrice?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="currentPrice" label="现价" width="80" align="right">
            <template #default="{ row }">
              <span class="num">{{ row.currentPrice?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="marketValue" label="市值" min-width="100" align="right">
            <template #default="{ row }">
              <span class="num highlight">{{ row.marketValue?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="profitLoss" label="盈亏" min-width="100" align="right">
            <template #default="{ row }">
              <span class="num" :class="row.profitLoss >= 0 ? 'profit' : 'loss'">
                {{ row.profitLoss >= 0 ? '+' : '' }}{{ row.profitLoss?.toFixed(2) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="profitLossRatio" label="收益率" width="90" align="right">
            <template #default="{ row }">
              <span class="num" :class="row.profitLossRatio >= 0 ? 'profit' : 'loss'">
                {{ row.profitLossRatio >= 0 ? '+' : '' }}{{ formatPercent(row.profitLossRatio) }}%
              </span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="positions.length === 0" description="暂无持仓" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue';
import { getAccount, getPositionList, refreshAccount, getAccountHistory } from '@/api';
import type { AccountResponse, PositionResponse, AccountHistoryResponse } from '@/api';
import { ElMessage } from 'element-plus';
import * as echarts from 'echarts';

const loading = ref(false);
const account = ref<AccountResponse>({
  id: 0,
  date: '',
  cash: 0,
  totalAsset: 0,
  marketValue: 0,
  profitLoss: 0,
  profitRate: 0,
});

const positions = ref<PositionResponse[]>([]);
const historyData = ref<AccountHistoryResponse[]>([]);
const chartRef = ref<HTMLElement | null>(null);
let chartInstance: echarts.ECharts | null = null;

const statCards = computed(() => [
  {
    label: '总资产',
    value: '¥' + formatMoney(account.value.totalAsset),
    color: 'cyan',
  },
  {
    label: '可用资金',
    value: '¥' + formatMoney(account.value.cash),
    color: 'purple',
  },
  {
    label: '持仓市值',
    value: '¥' + formatMoney(account.value.marketValue),
    color: 'blue',
  },
  {
    label: '浮动盈亏',
    value: (account.value.profitLoss >= 0 ? '+' : '') + formatMoney(account.value.profitLoss),
    color: account.value.profitLoss >= 0 ? 'profit' : 'loss',
  },
]);

const profitColor = computed(() => account.value.profitLoss >= 0 ? 'profit' : 'loss');

const getCurrentAccountId = (): number | undefined => {
  const saved = localStorage.getItem('currentAccountId');
  return saved ? parseInt(saved, 10) : undefined;
};

const formatMoney = (money: number | undefined): string => {
  if (money === undefined || money === null) return '0.00';
  return money.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
};

const formatPercent = (percent: number | undefined): string => {
  if (percent === undefined || percent === null) return '0.00';
  return (percent * 100).toFixed(2);
};

const fetchData = async () => {
  try {
    const accountId = getCurrentAccountId();
    const [accountRes, positionRes, historyRes] = await Promise.all([
      getAccount(accountId),
      getPositionList(accountId),
      getAccountHistory(accountId),
    ]);
    account.value = accountRes.data as AccountResponse;
    positions.value = (positionRes.data as unknown as PositionResponse[]) || [];
    historyData.value = (historyRes.data as AccountHistoryResponse[]) || [];
    updateChart();
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

const updateChart = () => {
  if (!chartRef.value) return;

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }

  if (historyData.value.length === 0) {
    chartInstance.clear();
    return;
  }

  const dates = historyData.value.map(item => item.date);
  const profits = historyData.value.map(item => item.profitLoss);
  const assets = historyData.value.map(item => item.totalAsset);

  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(21, 28, 44, 0.95)',
      borderColor: '#1e293b',
      textStyle: { color: '#f1f5f9' },
      axisPointer: {
        type: 'cross',
        crossStyle: { color: '#64748b' },
        lineStyle: { color: '#334155' },
      },
    },
    legend: {
      show: false,
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '10%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#1e293b' } },
      axisTick: { show: false },
      axisLabel: { color: '#64748b', fontSize: 11 },
    },
    yAxis: [
      {
        type: 'value',
        name: '盈亏',
        position: 'left',
        nameTextStyle: { color: '#64748b', fontSize: 11 },
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: '#1e293b', type: 'dashed' } },
        axisLabel: {
          color: '#64748b',
          fontSize: 11,
          formatter: (value: number) => {
            if (Math.abs(value) >= 10000) return (value / 10000).toFixed(1) + 'w';
            return value.toFixed(0);
          },
        },
      },
      {
        type: 'value',
        name: '总资产',
        position: 'right',
        nameTextStyle: { color: '#64748b', fontSize: 11 },
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { show: false },
        axisLabel: {
          color: '#64748b',
          fontSize: 11,
          formatter: (value: number) => {
            if (Math.abs(value) >= 10000) return (value / 10000).toFixed(1) + 'w';
            return value.toFixed(0);
          },
        },
      },
    ],
    series: [
      {
        name: '盈亏金额',
        type: 'line',
        data: profits,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 2 },
        itemStyle: {
          color: (params: any) => profits[params.dataIndex] >= 0 ? '#ef4444' : '#10b981',
          borderColor: '#151c2c',
          borderWidth: 2,
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(239, 68, 68, 0.25)' },
            { offset: 1, color: 'rgba(239, 68, 68, 0.02)' },
          ]),
        },
      },
      {
        name: '总资产',
        type: 'line',
        yAxisIndex: 1,
        data: assets,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#00d4ff' },
        itemStyle: {
          color: '#00d4ff',
          borderColor: '#151c2c',
          borderWidth: 2,
        },
      },
    ],
  };

  chartInstance.setOption(option);
};

const handleRefresh = async () => {
  try {
    loading.value = true;
    const accountId = getCurrentAccountId();
    if (accountId) {
      await refreshAccount(accountId);
      ElMessage.success('刷新成功');
      await fetchData();
    }
  } catch (error) {
    console.error('刷新失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleAccountChange = () => {
  fetchData();
};

const handleResize = () => {
  chartInstance?.resize();
};

onMounted(() => {
  fetchData();
  window.addEventListener('accountChanged', handleAccountChange);
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('accountChanged', handleAccountChange);
  window.removeEventListener('resize', handleResize);
  chartInstance?.dispose();
});

watch(historyData, () => {
  nextTick(() => updateChart());
});
</script>

<style scoped>
.dashboard {
  width: 100%;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  padding: 20px 24px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
}

.stat-glow {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
}

.stat-glow.cyan {
  background: linear-gradient(90deg, var(--accent-cyan), transparent);
}

.stat-glow.purple {
  background: linear-gradient(90deg, var(--accent-purple), transparent);
}

.stat-glow.blue {
  background: linear-gradient(90deg, #3b82f6, transparent);
}

.stat-glow.profit {
  background: linear-gradient(90deg, var(--accent-red), transparent);
}

.stat-glow.loss {
  background: linear-gradient(90deg, var(--accent-green), transparent);
}

.stat-content {
  position: relative;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  font-family: 'Roboto Mono', monospace;
}

.stat-value.cyan { color: var(--accent-cyan); }
.stat-value.purple { color: var(--accent-purple); }
.stat-value.blue { color: #3b82f6; }
.stat-value.profit { color: var(--accent-red); }
.stat-value.loss { color: var(--accent-green); }

/* 图表区 */
.chart-section {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.chart-legend {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot.cyan { background: var(--accent-cyan); }
.dot.profit { background: var(--accent-red); }
.dot.loss { background: var(--accent-green); }

.chart-wrapper {
  position: relative;
  height: 280px;
}

.chart-container {
  width: 100%;
  height: 100%;
}

.chart-empty {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: var(--text-muted);
}

.chart-empty svg {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

/* 持仓列表 */
.positions-section {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px 24px;
}

.refresh-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
}

.table-wrapper {
  margin-top: 16px;
}

.stock-code {
  font-family: 'Roboto Mono', monospace;
  font-size: 13px;
  color: var(--accent-cyan);
}

.stock-name {
  font-weight: 500;
  color: var(--text-primary);
}

.num {
  font-family: 'Roboto Mono', monospace;
  font-size: 13px;
  color: var(--text-primary);
}

.num.highlight {
  color: var(--accent-cyan);
}

.num.profit { color: var(--accent-red); }
.num.loss { color: var(--accent-green); }
</style>
