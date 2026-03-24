<template>
  <div class="position">
    <div class="toolbar-card">
      <div class="toolbar">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择快照日期"
          value-format="YYYY-MM-DD"
          style="width: 180px"
        />
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleRefresh">
          <svg viewBox="0 0 24 24" fill="none" class="btn-icon">
            <path d="M4 4V9H4.58152M19.5 14.5C19.113 16.604 18.1338 18.552 16.6567 20.0973C15.1796 21.6426 13.2612 22.7201 11.1292 23.1905C8.99716 23.6609 6.74671 23.5032 4.69438 22.7391C2.64204 21.975 0.875793 20.6392 0 19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M20 20V15H19.4185M4.58152 20C4.96848 17.896 5.94772 15.948 7.42482 14.4027C8.90191 12.8574 10.8203 11.7799 12.9523 11.3095C15.0843 10.8391 17.3348 10.9968 19.3871 11.7609C21.4395 12.525 23.2057 13.8608 24.0815 15.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          刷新
        </el-button>
      </div>
    </div>

    <div class="content-grid">
      <div class="position-card">
        <div class="card-header">
          <h3>当前持仓</h3>
        </div>
        <el-table :data="positions" stripe style="width: 100%" max-height="300" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
          <el-table-column prop="code" label="代码" width="100">
            <template #default="{ row }">
              <span class="stock-code">{{ row.code }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="名称" width="100" />
          <el-table-column prop="volume" label="持仓" width="90" align="right">
            <template #default="{ row }">
              <span class="value">{{ row.volume.toLocaleString() }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="costPrice" label="成本价" width="100" align="right">
            <template #default="{ row }">
              <span class="price">¥{{ row.costPrice?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="costAmount" label="成本额" width="110" align="right">
            <template #default="{ row }">
              <span class="price">¥{{ row.costAmount?.toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="positions.length === 0" description="暂无持仓" />
      </div>

      <div class="snapshot-card">
        <div class="card-header">
          <h3>持仓快照</h3>
          <span class="date-label">{{ selectedDate || '今日' }}</span>
        </div>
        <el-table :data="snapshots" stripe style="width: 100%" max-height="300" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
          <el-table-column prop="snapshotDate" label="快照日期" width="110" />
          <el-table-column prop="code" label="代码" width="100">
            <template #default="{ row }">
              <span class="stock-code">{{ row.code }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="名称" width="100" />
          <el-table-column prop="volume" label="持仓" width="90" align="right">
            <template #default="{ row }">
              <span class="value">{{ row.volume.toLocaleString() }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="costPrice" label="成本价" width="90" align="right">
            <template #default="{ row }">
              <span class="price">¥{{ row.costPrice?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="marketPrice" label="市场价" width="90" align="right">
            <template #default="{ row }">
              <span class="price highlight">¥{{ row.marketPrice?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="marketValue" label="市值" width="110" align="right">
            <template #default="{ row }">
              <span class="price highlight">¥{{ row.marketValue?.toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="snapshots.length === 0" description="暂无快照" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  getPositionList,
  getPositionSnapshots,
  type PositionResponse,
  type PositionSnapshotResponse,
} from '@/api';

const selectedDate = ref<string>('');
const positions = ref<PositionResponse[]>([]);
const snapshots = ref<PositionSnapshotResponse[]>([]);

const getCurrentAccountId = (): number | undefined => {
  const saved = localStorage.getItem('currentAccountId');
  return saved ? parseInt(saved, 10) : undefined;
};

const fetchPositions = async () => {
  const accountId = getCurrentAccountId();
  if (!accountId) return;
  try {
    const res = await getPositionList(accountId);
    positions.value = (res.data as unknown as PositionResponse[]) || [];
  } catch (error) {
    console.error('获取持仓失败:', error);
  }
};

const fetchSnapshots = async () => {
  const accountId = getCurrentAccountId();
  if (!accountId) return;
  try {
    const date = selectedDate.value || new Date().toISOString().split('T')[0];
    const res = await getPositionSnapshots(accountId, date);
    snapshots.value = (res.data as unknown as PositionSnapshotResponse[]) || [];
  } catch (error) {
    console.error('获取快照失败:', error);
  }
};

const handleSearch = () => {
  fetchPositions();
  fetchSnapshots();
};

const handleRefresh = () => {
  fetchPositions();
  fetchSnapshots();
};

const handleAccountChange = () => {
  fetchPositions();
  fetchSnapshots();
};

onMounted(async () => {
  await fetchPositions();
  await fetchSnapshots();
  window.addEventListener('accountChanged', handleAccountChange);
});

onUnmounted(() => {
  window.removeEventListener('accountChanged', handleAccountChange);
});
</script>

<style scoped>
.position {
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

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.position-card,
.snapshot-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.date-label {
  font-size: 13px;
  color: var(--accent-cyan);
  font-family: 'Roboto Mono', monospace;
}

.stock-code {
  font-family: 'Roboto Mono', monospace;
  color: var(--accent-cyan);
  font-size: 13px;
}

.value {
  font-family: 'Roboto Mono', monospace;
  color: var(--text-primary);
}

.price {
  font-family: 'Roboto Mono', monospace;
  color: var(--text-secondary);
}

.price.highlight {
  color: var(--accent-cyan);
}
</style>
