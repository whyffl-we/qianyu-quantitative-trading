<template>
  <div class="signal">
    <div class="toolbar-card">
      <div class="toolbar">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          value-format="YYYY-MM-DD"
          style="width: 180px"
          @change="handleDateChange"
        />
        <el-button type="primary" @click="handleRefresh">
          <svg viewBox="0 0 24 24" fill="none" class="btn-icon">
            <path d="M4 4V9H4.58152M19.5 14.5C19.113 16.604 18.1338 18.552 16.6567 20.0973C15.1796 21.6426 13.2612 22.7201 11.1292 23.1905C8.99716 23.6609 6.74671 23.5032 4.69438 22.7391C2.64204 21.975 0.875793 20.6392 0 19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M20 20V15H19.4185M4.58152 20C4.96848 17.896 5.94772 15.948 7.42482 14.4027C8.90191 12.8574 10.8203 11.7799 12.9523 11.3095C15.0843 10.8391 17.3348 10.9968 19.3871 11.7609C21.4395 12.525 23.2057 13.8608 24.0815 15.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          刷新
        </el-button>
      </div>
    </div>

    <div class="signal-card">
      <el-table :data="signals" stripe style="width: 100%" max-height="500" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
        <el-table-column prop="rank" label="排名" width="70" />
        <el-table-column prop="code" label="代码" width="100">
          <template #default="{ row }">
            <span class="stock-code">{{ row.code }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" width="100" />
        <el-table-column prop="action" label="信号" width="80">
          <template #default="{ row }">
            <span :class="row.action === 'BUY' ? 'signal-buy' : 'signal-sell'">
              {{ row.action === 'BUY' ? '买入' : '卖出' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="ratio" label="仓位" width="80">
          <template #default="{ row }">
            <span class="ratio">{{ ((row.ratio || 0) * 100).toFixed(0) }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分" width="80">
          <template #default="{ row }">
            <span class="score">{{ (row.score || 0).toFixed(1) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priceHint" label="参考价" width="100">
          <template #default="{ row }">
            <span class="price">{{ row.priceHint ? '¥' + row.priceHint.toFixed(2) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="信号原因" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="reason">{{ row.reason }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="signals.length === 0" description="暂无信号" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { getTodaySignals, getSignalsByDate, type SignalResponse } from '@/api';

const selectedDate = ref<string>(new Date().toISOString().split('T')[0]);
const signals = ref<SignalResponse[]>([]);

const fetchSignals = async () => {
  try {
    const res = selectedDate.value === new Date().toISOString().split('T')[0]
      ? await getTodaySignals()
      : await getSignalsByDate(selectedDate.value);
    signals.value = (res.data as unknown as SignalResponse[]) || [];
  } catch (error) {
    console.error('获取信号失败:', error);
    ElMessage.error('获取信号失败');
  }
};

const handleDateChange = () => {
  fetchSignals();
};

const handleRefresh = () => {
  fetchSignals();
};

onMounted(() => {
  fetchSignals();
});
</script>

<style scoped>
.signal {
  width: 100%;
}

.toolbar-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
}

.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.btn-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
}

.signal-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
}

.stock-code {
  font-family: 'Roboto Mono', monospace;
  color: var(--accent-cyan);
  font-size: 13px;
}

.signal-buy {
  display: inline-block;
  padding: 2px 10px;
  background: rgba(239, 68, 68, 0.15);
  color: var(--accent-red);
  border-radius: 4px;
  font-weight: 600;
  font-size: 13px;
}

.signal-sell {
  display: inline-block;
  padding: 2px 10px;
  background: rgba(16, 185, 129, 0.15);
  color: var(--accent-green);
  border-radius: 4px;
  font-weight: 600;
  font-size: 13px;
}

.ratio {
  font-family: 'Roboto Mono', monospace;
  color: var(--text-secondary);
}

.score {
  font-family: 'Roboto Mono', monospace;
  color: var(--accent-purple);
  font-weight: 600;
}

.price {
  font-family: 'Roboto Mono', monospace;
  color: var(--text-primary);
}

.reason {
  color: var(--text-muted);
  font-size: 13px;
}
</style>
