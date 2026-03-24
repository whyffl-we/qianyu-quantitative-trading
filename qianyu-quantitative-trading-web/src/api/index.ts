export interface PageRequest {
  currentPage?: number;
  pageSize?: number;
  search?: string;
}

export interface PageResponse<T> {
  total: number;
  currentPage: number;
  pageSize: number;
  data: T[];
}

// 账户相关
export { getAccount, getAccountList, createAccount, getPositionList, refreshAccount, deleteAccount, getAccountHistory } from './account';
export type { AccountResponse, PositionResponse, CreateAccountRequest, AccountHistoryResponse } from './account';
// 别名，方便其他模块使用
export { getAccountList as getSimulationAccountList } from './account';

// 行情相关
export { getKline, getRealtime, getRealtimeBatch, getStockList, searchStocks } from './market';
export type { KlineData, KlineItem, RealtimeQuote } from './market';

// 策略相关
export {
  getStrategyPage,
  getStrategyList,
  getStrategyById,
  createStrategy,
  updateStrategy,
  deleteStrategy,
  enableStrategy,
  disableStrategy,
  screenStrategy,
  generateStrategy,
  generateStrategyStream,
} from './strategy';
export type { StrategyResponse, CreateStrategyRequest, UpdateStrategyRequest, SignalResponse } from './strategy';

// 模拟交易相关
export {
  getSimulationRecordList,
  addSimulationRecord,
  deleteSimulationRecord,
  getPositionSnapshots,
  getTodaySignals,
  getSignalsByDate,
} from './simulation';
export type {
  SimulationRecordRequest,
  SimulationRecordResponse,
  PositionSnapshotResponse,
} from './simulation';