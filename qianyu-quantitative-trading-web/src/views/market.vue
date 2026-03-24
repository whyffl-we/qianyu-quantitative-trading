<template>
  <div class="market">
    <el-row :gutter="20">
      <!-- 股票列表 -->
      <el-col :span="8">
        <div class="stock-list-card">
          <div class="card-header">
            <h3>股票列表</h3>
            <div class="header-right">
              <div class="ws-status" :class="wsStatusClass"></div>
              <div class="search-box">
              <input
                v-model="searchCode"
                placeholder="搜索代码/名称..."
                @keyup.enter="handleSearch"
              />
              <button class="search-btn" @click="handleSearch">
                <svg viewBox="0 0 24 24" fill="none">
                  <circle cx="11" cy="11" r="8" stroke="currentColor" stroke-width="2"/>
                  <path d="M21 21L16.65 16.65" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </button>
            </div>
            </div>
          </div>
          <div class="stock-list" v-loading="loading">
            <div
              v-for="stock in stockList"
              :key="stock.stockCode"
              class="stock-item"
              :class="{ active: stock.stockCode === currentStock.stockCode }"
              @click="selectStock(stock)"
            >
              <div class="stock-info">
                <span class="stock-name">{{ stock.stockName }}</span>
                <span class="stock-code">{{ stock.stockCode }}</span>
              </div>
              <div class="stock-price" :class="stock.change >= 0 ? 'up' : 'down'">
                <span class="price">{{ stock.currentPrice?.toFixed(2) }}</span>
                <span class="change">
                  {{ stock.change >= 0 ? '+' : '' }}{{ stock.change?.toFixed(2) }}%
                </span>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- K线图 -->
      <el-col :span="16">
        <div class="kline-card">
          <div class="card-header">
            <div class="stock-title">
              <span class="name">{{ currentStock.stockName || '上证指数' }}</span>
              <span class="code">{{ currentStock.stockCode || '000001' }}</span>
            </div>
            <div class="kline-type">
              <button
                v-for="type in ['day', 'week', 'month']"
                :key="type"
                :class="{ active: klineType === type }"
                @click="handleTypeChange(type)"
              >
                {{ type === 'day' ? '日线' : type === 'week' ? '周线' : '月线' }}
              </button>
            </div>
          </div>
          <div ref="klineRef" class="kline-chart"></div>
          <div class="kline-info" v-if="currentStock.currentPrice">
            <div class="info-item">
              <span class="label">今开</span>
              <span class="value">{{ currentStock.openPrice?.toFixed(2) }}</span>
            </div>
            <div class="info-item">
              <span class="label">最高</span>
              <span class="value up">{{ currentStock.highPrice?.toFixed(2) }}</span>
            </div>
            <div class="info-item">
              <span class="label">最低</span>
              <span class="value down">{{ currentStock.lowPrice?.toFixed(2) }}</span>
            </div>
            <div class="info-item">
              <span class="label">成交量</span>
              <span class="value">{{ formatVolume(currentStock.volume) }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import * as echarts from 'echarts';
import { getKline, getRealtime, getRealtimeBatch, getStockList, searchStocks, type KlineData, type RealtimeQuote } from '@/api';
import { marketWebSocket } from '@/utils/websocket';

const searchCode = ref('');
const klineType = ref('day');
const currentStock = ref<RealtimeQuote>({} as RealtimeQuote);
const klineRef = ref<HTMLElement | null>(null);
let klineChart: echarts.ECharts | null = null;
const loading = ref(false);

const stockList = ref<RealtimeQuote[]>([]);

// WebSocket状态样式
const wsStatusClass = ref('disconnected');

const formatVolume = (volume: number | undefined): string => {
  if (volume === undefined || volume === null) return '0';
  if (volume >= 100000000) return (volume / 100000000).toFixed(2) + '亿';
  if (volume >= 10000) return (volume / 10000).toFixed(2) + '万';
  return volume.toString();
};

const initKlineChart = () => {
  if (!klineRef.value) return;
  klineChart = echarts.init(klineRef.value);
};

const loadKlineData = async () => {
  if (!currentStock.value.stockCode) return;
  if (!klineChart) {
    initKlineChart();
  }
  try {
    const res = await getKline(currentStock.value.stockCode, klineType.value);
    const klineData = res.data as unknown as KlineData;
    if (klineData && klineData.data) {
      updateKlineChart(klineData.data);
    } else {
      renderMockKline();
    }
  } catch (error) {
    console.error('获取K线数据失败:', error);
    renderMockKline();
  }
};

const updateKlineChart = (data: KlineData['data']) => {
  if (!klineChart) return;

  const dates = data.map((item) => item.time);
  const opens = data.map((item) => item.open);
  const closes = data.map((item) => item.close);
  const highs = data.map((item) => item.high);
  const lows = data.map((item) => item.low);
  const volumes = data.map((item) => item.volume);

  const ma5 = calculateMA(closes, 5);
  const ma10 = calculateMA(closes, 10);
  const ma20 = calculateMA(closes, 20);

  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(21, 28, 44, 0.95)',
      borderColor: '#1e293b',
      textStyle: { color: '#f1f5f9' },
      formatter: (params: any) => {
        let result = `<div style="font-weight:600;margin-bottom:8px;">${params[0].axisValue}</div>`;
        params.forEach((param: any) => {
          if (param.seriesName === 'K线') {
            result += `<div style="display:flex;justify-content:space-between;gap:16px;">
              <span>开盘:</span><span style="color:#ef4444;">${param.data[1].toFixed(2)}</span>
              <span>收盘:</span><span style="color:#ef4444;">${param.data[2].toFixed(2)}</span>
            </div>
            <div style="display:flex;justify-content:space-between;gap:16px;">
              <span>最高:</span><span style="color:#ef4444;">${param.data[3].toFixed(2)}</span>
              <span>最低:</span><span style="color:#10b981;">${param.data[4].toFixed(2)}</span>
            </div>`;
          } else if (param.seriesName === '成交量') {
            result += `<div style="display:flex;justify-content:space-between;gap:8px;">
              <span>${param.seriesName}:</span><span>${(param.value / 10000).toFixed(2)}万</span>
            </div>`;
          } else {
            result += `<div style="display:flex;justify-content:space-between;gap:8px;">
              <span>${param.seriesName}:</span><span>${param.value?.toFixed(2) || '-'}</span>
            </div>`;
          }
        });
        return result;
      },
    },
    grid: [
      { left: '10%', right: '8%', top: '10%', height: '50%' },
      { left: '10%', right: '8%', top: '65%', height: '25%' },
    ],
    xAxis: [
      { type: 'category', data: dates, gridIndex: 0, boundaryGap: false, axisLine: { lineStyle: { color: '#1e293b' } }, axisLabel: { color: '#64748b' } },
      { type: 'category', data: dates, gridIndex: 1, boundaryGap: false, axisLine: { lineStyle: { color: '#1e293b' } }, axisLabel: { color: '#64748b' } },
    ],
    yAxis: [
      { scale: true, gridIndex: 0, axisLine: { show: false }, splitLine: { lineStyle: { color: '#1e293b', type: 'dashed' } }, axisLabel: { color: '#64748b' } },
      { scale: true, gridIndex: 1, axisLine: { show: false }, splitLine: { show: false }, axisLabel: { color: '#64748b' } },
    ],
    series: [
      {
        name: 'K线',
        type: 'candlestick',
        data: opens.map((o, i) => [o, closes[i], lows[i], highs[i]]),
        xAxisIndex: 0,
        yAxisIndex: 0,
        itemStyle: {
          color: '#ef4444',
          color0: '#10b981',
          borderColor: '#ef4444',
          borderColor0: '#10b981',
        },
      },
      { name: 'MA5', type: 'line', data: ma5, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#FF6B6B' }, symbol: 'none' },
      { name: 'MA10', type: 'line', data: ma10, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#4ECDC4' }, symbol: 'none' },
      { name: 'MA20', type: 'line', data: ma20, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#FFE66D' }, symbol: 'none' },
      { name: '成交量', type: 'bar', data: volumes, xAxisIndex: 1, yAxisIndex: 1, itemStyle: { color: '#334155' } },
    ],
  };

  klineChart.setOption(option);
};

const renderMockKline = () => {
  if (!klineChart) return;

  const dates: string[] = [];
  const opens: number[] = [];
  const closes: number[] = [];
  const highs: number[] = [];
  const lows: number[] = [];
  const volumes: number[] = [];

  for (let i = 0; i < 30; i++) {
    const date = new Date();
    date.setDate(date.getDate() - (30 - i));
    dates.push(date.toISOString().split('T')[0]);

    const basePrice = 10 + Math.random() * 5;
    opens.push(basePrice);
    closes.push(basePrice + (Math.random() - 0.5) * 2);
    highs.push(Math.max(basePrice, closes[i]) + Math.random());
    lows.push(Math.min(basePrice, closes[i]) - Math.random());
    volumes.push(Math.floor(Math.random() * 10000000) + 1000000);
  }

  const closesForMa = closes;
  const ma5 = calculateMA(closesForMa, 5);
  const ma10 = calculateMA(closesForMa, 10);
  const ma20 = calculateMA(closesForMa, 20);

  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(21, 28, 44, 0.95)',
      borderColor: '#1e293b',
      textStyle: { color: '#f1f5f9' },
      formatter: (params: any) => {
        let result = `<div style="font-weight:600;margin-bottom:8px;">${params[0].axisValue}</div>`;
        params.forEach((param: any) => {
          if (param.seriesName === 'K线') {
            result += `<div style="display:flex;justify-content:space-between;gap:16px;">
              <span>开盘:</span><span style="color:#ef4444;">${param.data[1].toFixed(2)}</span>
              <span>收盘:</span><span style="color:#ef4444;">${param.data[2].toFixed(2)}</span>
            </div>
            <div style="display:flex;justify-content:space-between;gap:16px;">
              <span>最高:</span><span style="color:#ef4444;">${param.data[3].toFixed(2)}</span>
              <span>最低:</span><span style="color:#10b981;">${param.data[4].toFixed(2)}</span>
            </div>`;
          } else if (param.seriesName === '成交量') {
            result += `<div style="display:flex;justify-content:space-between;gap:8px;">
              <span>${param.seriesName}:</span><span>${(param.value / 10000).toFixed(2)}万</span>
            </div>`;
          } else {
            result += `<div style="display:flex;justify-content:space-between;gap:8px;">
              <span>${param.seriesName}:</span><span>${param.value?.toFixed(2) || '-'}</span>
            </div>`;
          }
        });
        return result;
      },
    },
    grid: [
      { left: '10%', right: '8%', top: '10%', height: '50%' },
      { left: '10%', right: '8%', top: '65%', height: '25%' },
    ],
    xAxis: [
      { type: 'category', data: dates, gridIndex: 0, boundaryGap: false, axisLine: { lineStyle: { color: '#1e293b' } }, axisLabel: { color: '#64748b' } },
      { type: 'category', data: dates, gridIndex: 1, boundaryGap: false, axisLine: { lineStyle: { color: '#1e293b' } }, axisLabel: { color: '#64748b' } },
    ],
    yAxis: [
      { scale: true, gridIndex: 0, axisLine: { show: false }, splitLine: { lineStyle: { color: '#1e293b', type: 'dashed' } }, axisLabel: { color: '#64748b' } },
      { scale: true, gridIndex: 1, axisLine: { show: false }, splitLine: { show: false }, axisLabel: { color: '#64748b' } },
    ],
    series: [
      { name: 'K线', type: 'candlestick', data: opens.map((o, i) => [o, closes[i], lows[i], highs[i]]), xAxisIndex: 0, yAxisIndex: 0, itemStyle: { color: '#ef4444', color0: '#10b981', borderColor: '#ef4444', borderColor0: '#10b981' } },
      { name: 'MA5', type: 'line', data: ma5, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#FF6B6B' }, symbol: 'none' },
      { name: 'MA10', type: 'line', data: ma10, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#4ECDC4' }, symbol: 'none' },
      { name: 'MA20', type: 'line', data: ma20, smooth: true, xAxisIndex: 0, yAxisIndex: 0, lineStyle: { width: 1, color: '#FFE66D' }, symbol: 'none' },
      { name: '成交量', type: 'bar', data: volumes, xAxisIndex: 1, yAxisIndex: 1, itemStyle: { color: '#334155' } },
    ],
  };

  klineChart.setOption(option);
};

const calculateMA = (data: number[], period: number): (number | null)[] => {
  const result: (number | null)[] = [];
  for (let i = 0; i < data.length; i++) {
    if (i < period - 1) {
      result.push(null);
    } else {
      let sum = 0;
      for (let j = 0; j < period; j++) {
        sum += data[i - j];
      }
      result.push(+(sum / period).toFixed(2));
    }
  }
  return result;
};

const selectStock = async (stock: RealtimeQuote) => {
  currentStock.value = stock;
  await loadKlineData();
};

const handleSearch = async () => {
  if (!searchCode.value) {
    await loadStockList();
    return;
  }
  loading.value = true;
  try {
    const res = await searchStocks(searchCode.value);
    const stocks = res.data as unknown as RealtimeQuote[];
    if (stocks && stocks.length > 0) {
      stockList.value = stocks;
      selectStock(stockList.value[0]);
    }
  } catch (error) {
    console.error('搜索失败:', error);
  } finally {
    loading.value = false;
  }
};

const loadStockList = async () => {
  loading.value = true;
  try {
    const res = await getStockList();
    const stocks = res.data as unknown as RealtimeQuote[];
    if (stocks && stocks.length > 0) {
      stockList.value = stocks;
    }
  } catch (error) {
    console.error('获取股票列表失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleTypeChange = (type: string) => {
  klineType.value = type;
  loadKlineData();
};

const handleResize = () => {
  klineChart?.resize();
};

/**
 * 初始化WebSocket连接
 */
const initWebSocket = async () => {
  try {
    await marketWebSocket.connect();
    wsStatusClass.value = 'connected';

    // 连接成功后订阅当前列表中的股票
    if (stockList.value.length > 0) {
      const codes = stockList.value.map(s => s.stockCode);
      marketWebSocket.subscribe(codes);
    }
  } catch (error) {
    wsStatusClass.value = 'disconnected';
  }
};

/**
 * 处理WebSocket消息
 */
const handleWsMessage = (message: { type: string; data?: RealtimeQuote }) => {
  if (message.type === 'quote' && message.data) {
    const quote = message.data;
    // 更新stockList中的对应股票
    const index = stockList.value.findIndex(s => s.stockCode === quote.stockCode);
    if (index !== -1) {
      stockList.value[index] = quote;
      // 如果是当前选中的股票，也更新currentStock
      if (currentStock.value.stockCode === quote.stockCode) {
        currentStock.value = quote;
      }
    }
  }
};

onMounted(async () => {
  initKlineChart();
  await loadStockList();
  if (stockList.value.length > 0) {
    currentStock.value = stockList.value[0];
    await loadKlineData();
  }
  window.addEventListener('resize', handleResize);

  // 初始化WebSocket
  await initWebSocket();

  // 监听WebSocket消息
  marketWebSocket.onMessage(handleWsMessage);

  // 监听连接状态
  marketWebSocket.onConnect(() => {
    wsStatusClass.value = 'connected';
    // 重连后重新订阅
    if (stockList.value.length > 0) {
      const codes = stockList.value.map(s => s.stockCode);
      marketWebSocket.subscribe(codes);
    }
  });

  marketWebSocket.onDisconnect(() => {
    wsStatusClass.value = 'disconnected';
  });
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  klineChart?.dispose();
  marketWebSocket.disconnect();
});
</script>

<style scoped>
.market {
  width: 100%;
}

.stock-list-card,
.kline-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  height: calc(100vh - 180px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.ws-status {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-muted);
}

.ws-status.connected {
  background: var(--accent-green);
  box-shadow: 0 0 6px var(--accent-green);
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.stock-title {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.stock-title .name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.stock-title .code {
  font-size: 14px;
  color: var(--text-muted);
  font-family: 'Roboto Mono', monospace;
}

/* 搜索框 */
.search-box {
  display: flex;
  gap: 8px;
}

.search-box input {
  width: 180px;
  padding: 8px 12px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 6px;
  color: var(--text-primary);
  font-size: 13px;
  outline: none;
  transition: border-color 0.3s;
}

.search-box input:focus {
  border-color: var(--accent-cyan);
}

.search-box input::placeholder {
  color: var(--text-muted);
}

.search-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--accent-cyan);
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.search-btn svg {
  width: 16px;
  height: 16px;
  color: #0a0e17;
}

.search-btn:hover {
  opacity: 0.8;
}

/* K线类型切换 */
.kline-type {
  display: flex;
  gap: 4px;
  background: var(--bg-secondary);
  padding: 4px;
  border-radius: 6px;
}

.kline-type button {
  padding: 6px 14px;
  background: transparent;
  border: none;
  border-radius: 4px;
  color: var(--text-muted);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.kline-type button:hover {
  color: var(--text-primary);
}

.kline-type button.active {
  background: var(--accent-cyan);
  color: #0a0e17;
}

/* 股票列表 */
.stock-list {
  height: calc(100% - 80px);
  overflow-y: auto;
}

.stock-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
}

.stock-item:hover {
  background: var(--bg-hover);
}

.stock-item.active {
  background: rgba(0, 212, 255, 0.1);
  border-left: 2px solid var(--accent-cyan);
}

.stock-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stock-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.stock-code {
  font-size: 12px;
  color: var(--text-muted);
  font-family: 'Roboto Mono', monospace;
}

.stock-price {
  text-align: right;
}

.stock-price .price {
  display: block;
  font-size: 14px;
  font-weight: 600;
  font-family: 'Roboto Mono', monospace;
  color: var(--text-primary);
}

.stock-price .change {
  font-size: 12px;
  font-family: 'Roboto Mono', monospace;
}

.stock-price.up .change { color: var(--accent-red); }
.stock-price.down .change { color: var(--accent-green); }

/* K线图 */
.kline-chart {
  width: 100%;
  height: 400px;
}

.kline-info {
  display: flex;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
  margin-top: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 12px;
  color: var(--text-muted);
}

.info-item .value {
  font-size: 14px;
  font-weight: 500;
  font-family: 'Roboto Mono', monospace;
  color: var(--text-primary);
}

.info-item .value.up { color: var(--accent-red); }
.info-item .value.down { color: var(--accent-green); }
</style>
