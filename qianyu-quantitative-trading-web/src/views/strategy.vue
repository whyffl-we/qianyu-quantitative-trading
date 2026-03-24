<template>
  <div class="strategy">
    <div class="toolbar-card">
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <svg viewBox="0 0 24 24" fill="none" class="btn-icon">
            <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          新增策略
        </el-button>
        <el-button type="success" @click="handleScreen" :disabled="!selectedStrategyId">
          <svg viewBox="0 0 24 24" fill="none" class="btn-icon">
            <path d="M22 12H18L15 21L9 3L6 12H2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          策略选股
        </el-button>
        <el-button type="warning" @click="handleAiGenerate">
          <svg viewBox="0 0 24 24" fill="none" class="btn-icon">
            <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          AI生成
        </el-button>
      </div>
    </div>

    <div class="strategy-list-card">
      <el-table
        ref="tableRef"
        :data="strategyList"
        stripe
        style="width: 100%"
        @row-click="handleRowClick"
        :row-class-name="getRowClassName"
        :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }"
      >
        <el-table-column width="50" align="center">
          <template #default="{ row }">
            <el-radio v-model="selectedStrategyId" :value="row.id">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="策略名称" width="140">
          <template #default="{ row }">
            <span class="strategy-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <span class="type-tag" :class="row.type.toLowerCase()">{{ row.type }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="config" label="配置" min-width="180">
          <template #default="{ row }">
            <el-tooltip :content="formatConfigFull(row.config)" placement="top" :show-after="500">
              <span class="config-preview">{{ formatConfig(row.config) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <span :class="row.status === 1 ? 'status-active' : 'status-inactive'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            <span class="desc-text" :title="row.description">{{ row.description }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="primary" text @click="handleEdit(row)">编辑</el-button>
              <el-button :type="row.status === 1 ? 'warning' : 'success'" text @click="handleToggleStatus(row)">
                {{ row.status === 1 ? '停用' : '启用' }}
              </el-button>
              <el-button type="danger" text @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="strategyList.length === 0" description="暂无策略" />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="策略名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入策略名称" />
        </el-form-item>
        <el-form-item label="策略类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择策略类型" style="width: 100%">
            <el-option label="MA均线策略" value="MA" />
            <el-option label="MACD策略" value="MACD" />
            <el-option label="RSI策略" value="RSI" />
            <el-option label="BOLL策略" value="BOLL" />
          </el-select>
        </el-form-item>
        <el-form-item label="策略配置" prop="config">
          <el-input
            v-model="formData.config"
            type="textarea"
            :rows="4"
            placeholder='{"shortPeriod":5,"longPeriod":20}'
            class="config-textarea"
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="请输入策略描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 选股结果对话框 -->
    <el-dialog v-model="screenDialogVisible" title="策略选股结果" width="700px">
      <el-table :data="screenResults" stripe style="width: 100%" max-height="400" :header-cell-style="{ background: 'rgba(0, 212, 255, 0.05)' }">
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
            {{ (row.ratio * 100).toFixed(0) }}%
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分" width="80">
          <template #default="{ row }">
            {{ row.score?.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="信号原因" min-width="120" show-overflow-tooltip />
      </el-table>
      <el-empty v-if="screenResults.length === 0" description="暂无选股结果" />
    </el-dialog>

    <!-- AI生成对话框 -->
    <el-dialog v-model="aiDialogVisible" title="AI生成策略" width="600px" :close-on-click-modal="false">
      <div class="ai-generator">
        <el-input
          v-model="aiInput"
          type="textarea"
          :rows="4"
          placeholder="描述你想要的策略，例如：帮我生成一个基于RSI的超买超卖策略，当RSI低于30时买入，高于70时卖出"
        />
        <div class="ai-tips">
          <span class="tips-label">提示：</span>
          <span class="tips-text">可以描述策略类型、技术指标、交易逻辑等，AI会自动生成合适的策略配置</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="aiDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAiSubmit" :loading="aiLoading">生成</el-button>
      </template>
    </el-dialog>

    <!-- AI生成结果对话框 -->
    <el-dialog v-model="aiResultDialogVisible" title="AI生成中..." width="700px" :close-on-click-modal="false" :show-close="!aiLoading">
      <div class="ai-result" v-loading="aiLoading">
        <pre v-if="aiResult">{{ aiResult }}</pre>
        <span v-else class="ai-waiting">正在生成策略，请稍候...</span>
      </div>
      <template #footer v-if="!aiLoading">
        <el-button @click="aiResultDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleCreateFromAiResult">创建策略</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import {
  getStrategyList,
  createStrategy,
  updateStrategy,
  deleteStrategy,
  enableStrategy,
  disableStrategy,
  screenStrategy,
  generateStrategy,
  generateStrategyStream,
  type StrategyResponse,
  type CreateStrategyRequest,
  type SignalResponse,
} from '@/api';

const strategyList = ref<StrategyResponse[]>([]);
const dialogVisible = ref(false);
const dialogTitle = ref('新增策略');
const isEdit = ref(false);
const formRef = ref<FormInstance | null>(null);
const tableRef = ref<any>(null);
const selectedStrategyId = ref<number | null>(null);
const screenDialogVisible = ref(false);
const screenResults = ref<SignalResponse[]>([]);
const aiDialogVisible = ref(false);
const aiInput = ref('');
const aiLoading = ref(false);
const aiResult = ref('');
const aiResultDialogVisible = ref(false);

const formData = ref<CreateStrategyRequest>({
  name: '',
  type: 'MA',
  config: '{"shortPeriod":5,"longPeriod":20,"stopLossRatio":0.05,"takeProfitRatio":0.15,"tradeRatio":0.25}',
  description: '',
  status: 1,
});

const formRules: FormRules = {
  name: [{ required: true, message: '请输入策略名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择策略类型', trigger: 'change' }],
  config: [{ required: true, message: '请输入策略配置', trigger: 'blur' }],
};

const formatConfig = (config: string): string => {
  if (!config) return '';
  try {
    const obj = JSON.parse(config);
    // 单行显示关键参数
    const short = Object.entries(obj).slice(0, 3).map(([k, v]) => `${k}:${v}`).join(', ');
    return short + (Object.keys(obj).length > 3 ? '...' : '');
  } catch {
    return config;
  }
};

const formatConfigFull = (config: string): string => {
  if (!config) return '';
  try {
    const obj = JSON.parse(config);
    return JSON.stringify(obj, null, 2);
  } catch {
    return config;
  }
};

const getRowClassName = ({ row }: { row: StrategyResponse }) => {
  return row.id === selectedStrategyId.value ? 'selected-row' : '';
};

const handleRowClick = (row: StrategyResponse) => {
  selectedStrategyId.value = row.id;
};

const fetchStrategyList = async () => {
  try {
    const res = await getStrategyList();
    strategyList.value = (res.data as unknown as StrategyResponse[]) || [];
  } catch (error) {
    console.error('获取策略列表失败:', error);
  }
};

const handleScreen = async () => {
  if (!selectedStrategyId.value) {
    ElMessage.warning('请先选择要筛选的策略');
    return;
  }
  try {
    const res = await screenStrategy(selectedStrategyId.value, 10);
    screenResults.value = (res.data as unknown as SignalResponse[]) || [];
    screenDialogVisible.value = true;
  } catch (error) {
    console.error('策略筛选失败:', error);
    ElMessage.error('策略筛选失败');
  }
};

const handleAdd = () => {
  isEdit.value = false;
  dialogTitle.value = '新增策略';
  formData.value = {
    name: '',
    type: 'MA',
    config: '{"shortPeriod":5,"longPeriod":20,"stopLossRatio":0.05,"takeProfitRatio":0.15,"tradeRatio":0.25}',
    description: '',
    status: 1,
  };
  dialogVisible.value = true;
};

const handleEdit = (row: StrategyResponse) => {
  isEdit.value = true;
  dialogTitle.value = '编辑策略';
  formData.value = {
    id: row.id,
    name: row.name,
    type: row.type,
    config: row.config,
    description: row.description,
    status: row.status,
  };
  dialogVisible.value = true;
};

const handleToggleStatus = async (row: StrategyResponse) => {
  try {
    if (row.status === 1) {
      await disableStrategy(row.id);
      ElMessage.success('策略已停用');
    } else {
      await enableStrategy(row.id);
      ElMessage.success('策略已启用');
    }
    await fetchStrategyList();
  } catch (error) {
    console.error('切换状态失败:', error);
  }
};

const handleDelete = async (row: StrategyResponse) => {
  try {
    await ElMessageBox.confirm(`确定要删除策略"${row.name}"吗？`, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    });
    await deleteStrategy(row.id);
    ElMessage.success('删除成功');
    await fetchStrategyList();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
    }
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;
  try {
    await formRef.value.validate();
    if (isEdit.value) {
      await updateStrategy({
        id: formData.value.id as number,
        name: formData.value.name,
        type: formData.value.type,
        config: formData.value.config,
        description: formData.value.description,
        status: formData.value.status,
      });
      ElMessage.success('更新成功');
    } else {
      await createStrategy(formData.value);
      ElMessage.success('创建成功');
    }
    dialogVisible.value = false;
    await fetchStrategyList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

const handleDialogClose = () => {
  formRef.value?.resetFields();
};

const handleAiGenerate = () => {
  aiInput.value = '';
  aiDialogVisible.value = true;
};

const handleAiSubmit = async () => {
  if (!aiInput.value.trim()) {
    ElMessage.warning('请输入策略需求描述');
    return;
  }
  aiLoading.value = true;
  aiResult.value = '';
  aiDialogVisible.value = false;
  aiResultDialogVisible.value = true;

  let fullJson = '';
  let typewriterTimer: number | null = null;

  // 打字机效果：逐步显示
  const startTypewriter = () => {
    let index = 0;
    typewriterTimer = window.setInterval(() => {
      if (index < fullJson.length) {
        aiResult.value = fullJson.slice(0, index + 1);
        index++;
      } else {
        if (typewriterTimer) {
          clearInterval(typewriterTimer);
          typewriterTimer = null;
        }
      }
    }, 10);
  };

  generateStrategyStream(
    aiInput.value,
    (text) => {
      fullJson += text;
      // 收到新片段时，如果loading还在显示，就取消
      if (aiLoading.value) {
        aiLoading.value = false;
      }
      // 如果打字机没在运行，就启动
      if (!typewriterTimer) {
        startTypewriter();
      }
    },
    () => {
      // 完成时确保显示全部内容
      aiLoading.value = false;
      if (typewriterTimer) {
        clearInterval(typewriterTimer);
        typewriterTimer = null;
      }
      aiResult.value = fullJson;
      ElMessage.success('策略生成完成');
    },
    (error) => {
      aiLoading.value = false;
      if (typewriterTimer) {
        clearInterval(typewriterTimer);
        typewriterTimer = null;
      }
      ElMessage.error('策略生成失败: ' + error);
    }
  );
};

const handleCreateFromAiResult = async () => {
  if (!aiResult.value.trim()) {
    ElMessage.warning('没有生成的策略内容');
    return;
  }
  try {
    const strategy = JSON.parse(aiResult.value);
    await createStrategy({
      name: strategy.name,
      type: strategy.type,
      config: typeof strategy.config === 'string' ? strategy.config : JSON.stringify(strategy.config),
      description: strategy.description || '',
      status: 1,
    });
    ElMessage.success(`策略"${strategy.name}"创建成功`);
    aiResultDialogVisible.value = false;
    await fetchStrategyList();
  } catch (error) {
    console.error('创建策略失败:', error);
    ElMessage.error('策略格式错误，无法创建');
  }
};

onMounted(() => {
  fetchStrategyList();
});
</script>

<style scoped>
.strategy {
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
}

.btn-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
}

.strategy-list-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
}

.strategy-name {
  font-weight: 500;
  color: var(--text-primary);
}

.type-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-tag.ma { background: rgba(0, 212, 255, 0.15); color: var(--accent-cyan); }
.type-tag.macd { background: rgba(124, 58, 237, 0.15); color: var(--accent-purple); }
.type-tag.rsi { background: rgba(245, 158, 11, 0.15); color: #f59e0b; }
.type-tag.boll { background: rgba(236, 72, 153, 0.15); color: #ec4899; }

.config-preview {
  font-family: 'Roboto Mono', monospace;
  font-size: 12px;
  color: var(--text-secondary);
  cursor: pointer;
  display: inline-block;
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-active {
  color: var(--accent-green);
  font-weight: 500;
}

.status-inactive {
  color: var(--text-muted);
}

.desc-text {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
  color: var(--text-secondary);
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
}

.action-buttons .el-button {
  padding: 2px 6px;
  font-size: 12px;
}

.stock-code {
  font-family: 'Roboto Mono', monospace;
  color: var(--accent-cyan);
  font-size: 13px;
}

.signal-buy { color: var(--accent-red); font-weight: 600; }
.signal-sell { color: var(--accent-green); font-weight: 600; }

:deep(.selected-row) {
  background-color: rgba(0, 212, 255, 0.1) !important;
}

:deep(.config-textarea textarea) {
  font-family: 'Roboto Mono', monospace !important;
  font-size: 12px !important;
}

.ai-generator {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-tips {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--text-muted);
  padding: 8px 12px;
  background: var(--bg-secondary);
  border-radius: 6px;
}

.tips-label {
  font-weight: 500;
  color: var(--accent-cyan);
}

.ai-result {
  min-height: 200px;
  max-height: 400px;
  overflow-y: auto;
  padding: 12px;
  background: var(--bg-secondary);
  border-radius: 8px;
}

.ai-result pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  font-family: 'Roboto Mono', monospace;
  font-size: 13px;
  color: var(--text-primary);
}

.ai-waiting {
  color: var(--text-muted);
  font-style: italic;
}
</style>
