<template>
  <div class="simulation">
    <el-row :gutter="20">
      <!-- 交易表单 -->
      <el-col :span="12">
        <div class="form-card">
          <div class="card-header">
            <h3>模拟交易</h3>
          </div>
          <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
            <el-form-item label="交易日期" prop="tradeDate">
              <el-date-picker
                v-model="formData.tradeDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="股票代码" prop="code">
              <el-input v-model="formData.code" placeholder="如 600000" />
            </el-form-item>
            <el-form-item label="股票名称" prop="name">
              <el-input v-model="formData.name" placeholder="如 浦发银行" />
            </el-form-item>
            <el-form-item label="交易方向" prop="direction">
              <div class="direction-selector">
                <button
                  type="button"
                  :class="['dir-btn', 'buy', { active: formData.direction === 'BUY' }]"
                  @click="formData.direction = 'BUY'"
                >
                  买入
                </button>
                <button
                  type="button"
                  :class="['dir-btn', 'sell', { active: formData.direction === 'SELL' }]"
                  @click="formData.direction = 'SELL'"
                >
                  卖出
                </button>
              </div>
            </el-form-item>
            <el-form-item label="价格" prop="price">
              <el-input-number
                v-model="formData.price"
                :precision="2"
                :step="0.01"
                :min="0.01"
                :max="9999"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="数量" prop="volume">
              <el-input-number
                v-model="formData.volume"
                :step="100"
                :min="100"
                :max="99999999"
                style="width: 100%"
              />
              <div class="form-hint">数量必须是100的整数倍</div>
            </el-form-item>
            <el-form-item label="金额">
              <div class="amount-display">
                <span class="amount-value">¥{{ calculateAmount }}</span>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">
                提交交易
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 交易记录 -->
      <el-col :span="12">
        <div class="records-card">
          <div class="card-header">
            <h3>交易记录</h3>
            <el-button text @click="fetchRecords">
              <svg viewBox="0 0 24 24" fill="none" class="refresh-icon">
                <path d="M4 4V9H4.58152M19.5 14.5C19.113 16.604 18.1338 18.552 16.6567 20.0973C15.1796 21.6426 13.2612 22.7201 11.1292 23.1905C8.99716 23.6609 6.74671 23.5032 4.69438 22.7391C2.64204 21.975 0.875793 20.6392 0 19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <path d="M20 20V15H19.4185M4.58152 20C4.96848 17.896 5.94772 15.948 7.42482 14.4027C8.90191 12.8574 10.8203 11.7799 12.9523 11.3095C15.0843 10.8391 17.3348 10.9968 19.3871 11.7609C21.4395 12.525 23.2057 13.8608 24.0815 15.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
              刷新
            </el-button>
          </div>
          <el-table :data="records" stripe style="width: 100%" max-height="400" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
            <el-table-column prop="tradeDate" label="日期" width="100" />
            <el-table-column prop="code" label="代码" width="90">
              <template #default="{ row }">
                <span class="stock-code">{{ row.code }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="名称" width="80" />
            <el-table-column prop="direction" label="方向" width="60">
              <template #default="{ row }">
                <span :class="row.direction === 'BUY' ? 'dir-buy' : 'dir-sell'">
                  {{ row.direction === 'BUY' ? '买入' : '卖出' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="80" align="right">
              <template #default="{ row }">
                <span class="price">¥{{ row.price?.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="volume" label="数量" width="70" align="right" />
            <el-table-column prop="amount" label="金额" width="90" align="right">
              <template #default="{ row }">
                <span class="price">¥{{ row.amount?.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="60">
              <template #default="{ row }">
                <el-button type="danger" text @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="records.length === 0" description="暂无交易记录" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import {
  getSimulationRecordList,
  addSimulationRecord,
  deleteSimulationRecord,
  type SimulationRecordRequest,
  type SimulationRecordResponse,
} from '@/api';

const formRef = ref<FormInstance | null>(null);
const loading = ref(false);
const records = ref<SimulationRecordResponse[]>([]);

const getCurrentAccountId = (): number | undefined => {
  const saved = localStorage.getItem('currentAccountId');
  return saved ? parseInt(saved, 10) : undefined;
};

const formData = ref<SimulationRecordRequest>({
  accountId: undefined,
  tradeDate: new Date().toISOString().split('T')[0],
  code: '',
  name: '',
  direction: 'BUY',
  price: 10.0,
  volume: 1000,
});

const formRules: FormRules = {
  tradeDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  code: [{ required: true, message: '请输入股票代码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入股票名称', trigger: 'blur' }],
  direction: [{ required: true, message: '请选择交易方向', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  volume: [{ required: true, message: '请输入数量', trigger: 'blur' }],
};

const calculateAmount = computed(() => {
  if (!formData.value.price || !formData.value.volume) return '0.00';
  return (formData.value.price * formData.value.volume).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
});

const fetchRecords = async () => {
  try {
    const res = await getSimulationRecordList();
    records.value = (res.data as unknown as SimulationRecordResponse[]) || [];
  } catch (error) {
    console.error('获取交易记录失败:', error);
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;
  try {
    await formRef.value.validate();
    loading.value = true;
    formData.value.accountId = getCurrentAccountId();
    await addSimulationRecord(formData.value);
    ElMessage.success('添加成功');
    formRef.value.resetFields();
    formData.value.direction = 'BUY';
    formData.value.tradeDate = new Date().toISOString().split('T')[0];
    await fetchRecords();
  } catch (error) {
    console.error('添加失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleReset = () => {
  formRef.value?.resetFields();
  formData.value.direction = 'BUY';
  formData.value.tradeDate = new Date().toISOString().split('T')[0];
};

const handleDelete = async (row: SimulationRecordResponse) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    });
    await deleteSimulationRecord(row.id);
    ElMessage.success('删除成功');
    await fetchRecords();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
    }
  }
};

const handleAccountChange = () => {
  fetchRecords();
};

onMounted(async () => {
  await fetchRecords();
  window.addEventListener('accountChanged', handleAccountChange);
});

onUnmounted(() => {
  window.removeEventListener('accountChanged', handleAccountChange);
});
</script>

<style scoped>
.simulation {
  width: 100%;
}

.form-card,
.records-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.refresh-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
}

/* 方向选择器 */
.direction-selector {
  display: flex;
  gap: 12px;
}

.dir-btn {
  flex: 1;
  padding: 10px 20px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: transparent;
  color: var(--text-muted);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.dir-btn.buy.active {
  border-color: var(--accent-red);
  background: rgba(239, 68, 68, 0.1);
  color: var(--accent-red);
}

.dir-btn.sell.active {
  border-color: var(--accent-green);
  background: rgba(16, 185, 129, 0.1);
  color: var(--accent-green);
}

.form-hint {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 6px;
}

.amount-display {
  padding: 12px 16px;
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 8px;
}

.amount-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--accent-cyan);
  font-family: 'Roboto Mono', monospace;
}

.stock-code {
  font-family: 'Roboto Mono', monospace;
  color: var(--accent-cyan);
  font-size: 13px;
}

.price {
  font-family: 'Roboto Mono', monospace;
  font-size: 13px;
}

.dir-buy { color: var(--accent-red); font-weight: 500; }
.dir-sell { color: var(--accent-green); font-weight: 500; }
</style>
