<template>
  <div class="app-container">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="logo-text">QianYu</span>
      </div>

      <nav class="nav-menu">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          <component :is="item.icon" class="nav-icon" />
          <span class="nav-text">{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="time-display">
          <div class="time">{{ currentTime }}</div>
          <div class="date">{{ currentDate }}</div>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部栏 -->
      <header class="top-header">
        <div class="page-title">
          <h1>{{ pageTitle }}</h1>
          <div class="title-line"></div>
        </div>

        <div class="header-right">
          <div class="account-selector" @click="showAccountDropdown = !showAccountDropdown">
            <div class="account-info">
              <span class="account-label">当前账户</span>
              <span class="account-name">{{ currentAccountName }}</span>
            </div>
            <svg class="arrow-icon" :class="{ rotated: showAccountDropdown }" viewBox="0 0 24 24" fill="none">
              <path d="M6 9L12 15L18 9" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>

          <!-- 账户下拉 -->
          <div v-if="showAccountDropdown" class="account-dropdown">
            <div
              v-for="account in accountList"
              :key="account.id"
              class="dropdown-item"
              :class="{ active: account.id === currentAccountId }"
              @click="switchAccount(account.id)"
            >
              <span>{{ account.name || '账户' + account.id }}</span>
              <svg class="delete-icon" @click.stop="handleDeleteAccount(account.id)" viewBox="0 0 24 24" fill="none">
                <path d="M3 6H5H21" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <path d="M8 6V4C8 3.44772 8.44772 3 9 3H15C15.5523 3 16 3.44772 16 4V6M19 6V20C19 20.5523 18.5523 21 18 21H6C5.44772 21 5 20.5523 5 20V6H19Z" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <div class="dropdown-item add-account" @click="dialogVisible = true">
              <svg viewBox="0 0 24 24" fill="none">
                <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
              <span>添加账户</span>
            </div>
          </div>
        </div>
      </header>

      <!-- 页面内容 -->
      <div class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>

    <!-- 添加账户对话框 -->
    <el-dialog v-model="dialogVisible" title="创建新账户" width="420px" :close-on-click-modal="false">
      <div class="dialog-form">
        <div class="form-item">
          <label>账户名称</label>
          <el-input v-model="newAccountForm.name" placeholder="给账户起个名字" />
        </div>
        <div class="form-item">
          <label>初始资金</label>
          <el-input-number v-model="newAccountForm.initialCash" :min="10000" :step="10000" :precision="2" />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCreateAccount">创建</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { DataAnalysis, TrendCharts, Setting, Coin, Bell, Wallet } from '@element-plus/icons-vue';
import { getAccountList, createAccount, deleteAccount, type AccountResponse } from '@/api';

const route = useRoute();

const menuItems = [
  { path: '/dashboard', label: '账户', icon: DataAnalysis },
  { path: '/market', label: '行情', icon: TrendCharts },
  { path: '/strategy', label: '策略', icon: Setting },
  { path: '/simulation', label: '交易', icon: Coin },
  { path: '/signal', label: '信号', icon: Bell },
  { path: '/position', label: '持仓', icon: Wallet },
];

const accountList = ref<AccountResponse[]>([]);
const currentAccountId = ref<number | null>(null);
const dialogVisible = ref(false);
const showAccountDropdown = ref(false);
const newAccountForm = ref({ name: '', initialCash: 1000000 });

const currentTime = ref('');
const currentDate = ref('');
let timeInterval: number | null = null;

const pageTitle = computed(() => {
  const titleMap: Record<string, string> = {
    '/dashboard': '账户概览',
    '/market': '行情中心',
    '/strategy': '策略管理',
    '/simulation': '模拟交易',
    '/signal': '信号列表',
    '/position': '持仓查询',
  };
  return titleMap[route.path] || '千羽量化';
});

const currentAccountName = computed(() => {
  const account = accountList.value.find((a) => a.id === currentAccountId.value);
  return account?.name || account?.date || '选择账户';
});

const updateTime = () => {
  const now = new Date();
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  currentDate.value = now.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', weekday: 'short' });
};

const loadAccountList = async () => {
  try {
    const res = await getAccountList();
    accountList.value = (res.data as unknown as AccountResponse[]) || [];
    if (!currentAccountId.value && accountList.value.length > 0) {
      currentAccountId.value = accountList.value[0].id;
    }
  } catch (error) {
    console.error('获取账户列表失败:', error);
  }
};

const switchAccount = (accountId: number) => {
  currentAccountId.value = accountId;
  localStorage.setItem('currentAccountId', String(accountId));
  showAccountDropdown.value = false;
  ElMessage.success('已切换账户');
  window.dispatchEvent(new CustomEvent('accountChanged'));
};

const handleCreateAccount = async () => {
  try {
    await createAccount(newAccountForm.value);
    ElMessage.success('账户创建成功');
    dialogVisible.value = false;
    newAccountForm.value = { name: '', initialCash: 1000000 };
    await loadAccountList();
    window.dispatchEvent(new CustomEvent('accountChanged'));
  } catch (error) {
    console.error('创建账户失败:', error);
  }
};

const handleDeleteAccount = async (accountId: number) => {
  try {
    await deleteAccount(accountId);
    ElMessage.success('账户已删除');
    if (currentAccountId.value === accountId) {
      currentAccountId.value = null;
      localStorage.removeItem('currentAccountId');
    }
    await loadAccountList();
    window.dispatchEvent(new CustomEvent('accountChanged'));
  } catch (error) {
    console.error('删除账户失败:', error);
  }
};

onMounted(async () => {
  const savedAccountId = localStorage.getItem('currentAccountId');
  if (savedAccountId) {
    currentAccountId.value = parseInt(savedAccountId, 10);
  }
  await loadAccountList();
  updateTime();
  timeInterval = window.setInterval(updateTime, 1000);

  document.addEventListener('click', (e) => {
    if (!(e.target as Element).closest('.account-selector')) {
      showAccountDropdown.value = false;
    }
  });
});

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval);
});
</script>

<style scoped>
.app-container {
  display: flex;
  width: 100%;
  height: 100vh;
  background: var(--bg-primary);
}

/* 侧边栏 */
.sidebar {
  width: 220px;
  height: 100vh;
  background: linear-gradient(180deg, #0d1117 0%, #161b22 100%);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: relative;
}

.sidebar::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 1px;
  height: 100%;
  background: linear-gradient(180deg, var(--accent-cyan), transparent 50%);
  opacity: 0.3;
}

.logo {
  padding: 24px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 36px;
  height: 36px;
  color: var(--accent-cyan);
  filter: drop-shadow(0 0 8px rgba(0, 212, 255, 0.5));
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 2px;
}

.nav-menu {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  color: var(--text-secondary);
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 0;
  background: var(--accent-cyan);
  border-radius: 0 2px 2px 0;
  transition: height 0.3s ease;
}

.nav-item:hover {
  color: var(--text-primary);
  background: rgba(0, 212, 255, 0.05);
}

.nav-item.active {
  color: var(--accent-cyan);
  background: rgba(0, 212, 255, 0.1);
}

.nav-item.active::before {
  height: 24px;
}

.nav-icon {
  width: 20px;
  height: 20px;
}

.nav-text {
  font-size: 14px;
  font-weight: 500;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--border-color);
}

.time-display {
  text-align: center;
}

.time {
  font-size: 24px;
  font-weight: 600;
  color: var(--accent-cyan);
  font-family: 'Roboto Mono', monospace;
  letter-spacing: 2px;
}

.date {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

/* 主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-header {
  height: 72px;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color);
}

.page-title h1 {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  position: relative;
  padding-bottom: 8px;
}

.title-line {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 40px;
  height: 2px;
  background: linear-gradient(90deg, var(--accent-cyan), transparent);
}

.header-right {
  position: relative;
}

.account-selector {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.account-selector:hover {
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 2px rgba(0, 212, 255, 0.1);
}

.account-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.account-label {
  font-size: 11px;
  color: var(--text-muted);
}

.account-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.arrow-icon {
  width: 16px;
  height: 16px;
  color: var(--text-muted);
  transition: transform 0.3s ease;
}

.arrow-icon.rotated {
  transform: rotate(180deg);
}

.account-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 240px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 8px;
  z-index: 100;
  animation: fadeIn 0.2s ease;
}

.dropdown-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 6px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.dropdown-item:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.dropdown-item.active {
  background: rgba(0, 212, 255, 0.1);
  color: var(--accent-cyan);
}

.delete-icon {
  width: 16px;
  height: 16px;
  opacity: 0.5;
}

.delete-icon:hover {
  opacity: 1;
  color: var(--accent-red);
}

.dropdown-item.add-account {
  justify-content: flex-start;
  gap: 8px;
  color: var(--accent-cyan);
  border-top: 1px solid var(--border-color);
  margin-top: 8px;
  padding-top: 12px;
}

.dropdown-item.add-account svg {
  width: 16px;
  height: 16px;
}

.content-area {
  flex: 1;
  padding: 24px 32px;
  overflow-y: auto;
}

/* 对话框 */
.dialog-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-item label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
