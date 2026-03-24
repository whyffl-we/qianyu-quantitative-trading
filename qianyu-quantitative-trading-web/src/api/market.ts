import request from '@/utils/request';

export interface KlineItem {
  time: string;
  open: number;
  close: number;
  high: number;
  low: number;
  volume: number;
  amount: number;
}

export interface KlineData {
  stockCode: string;
  stockName: string;
  type: string;
  data: KlineItem[];
}

export interface RealtimeQuote {
  stockCode: string;
  stockName: string;
  currentPrice: number;
  change: number;
  changeRatio: number;
  openPrice: number;
  highPrice: number;
  lowPrice: number;
  volume: number;
  amount: number;
  preClose: number;
  time: string;
}

export const getKline = (code: string, type: string = 'day') => {
  return request.get<KlineData>('/market/kline', { params: { code, type } });
};

export const getRealtime = (code: string) => {
  return request.get<RealtimeQuote>('/market/realtime', { params: { code } });
};

export const getRealtimeBatch = (codes: string[]) => {
  return request.post<RealtimeQuote[]>('/market/realtime/batch', codes);
};

export const getStockList = () => {
  return request.get<RealtimeQuote[]>('/stock/list');
};

export const searchStocks = (keyword: string) => {
  return request.get<RealtimeQuote[]>('/stock/search', { params: { keyword } });
};