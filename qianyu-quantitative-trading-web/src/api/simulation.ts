import request from '@/utils/request';

export interface SimulationRecordRequest {
  accountId?: number;
  tradeDate?: string;
  code: string;
  name?: string;
  direction: 'BUY' | 'SELL';
  price: number;
  volume: number;
  remark?: string;
}

export interface SimulationRecordResponse {
  id: number;
  accountId: number;
  tradeDate: string;
  code: string;
  name: string;
  direction: string;
  price: number;
  volume: number;
  amount: number;
  realizedProfit?: number;
  remark?: string;
  createdTime: string;
}

export interface PositionSnapshotResponse {
  id: number;
  accountId: number;
  snapshotDate: string;
  code: string;
  name: string;
  volume: number;
  costPrice: number;
  marketPrice: number;
  marketValue: number;
}

export interface SignalResponse {
  rank: number;
  code: string;
  name: string;
  action: string;
  ratio: number;
  reason: string;
  priceHint: number;
  score: number;
}

export function getSimulationRecordList() {
  return request({
    url: '/simulation/today',
    method: 'get',
  });
}

export function addSimulationRecord(data: SimulationRecordRequest) {
  return request({
    url: '/simulation/record',
    method: 'post',
    data,
  });
}

export function deleteSimulationRecord(id: number) {
  return request({
    url: `/simulation/record/${id}`,
    method: 'delete',
  });
}

export function getPositionSnapshots(accountId: number, date: string) {
  return request({
    url: '/position/snapshots',
    method: 'get',
    params: { accountId, date },
  });
}

export function getTodaySignals() {
  return request({
    url: '/signal',
    method: 'get',
  });
}

export function getSignalsByDate(date: string) {
  return request({
    url: `/signal/${date}`,
    method: 'get',
  });
}