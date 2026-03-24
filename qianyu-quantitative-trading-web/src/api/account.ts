import request from '@/utils/request';

export interface AccountResponse {
  id: number;
  name?: string;
  date: string;
  cash: number;
  totalAsset: number;
  marketValue: number;
  profitLoss: number;
  profitRate: number;
}

export interface AccountHistoryResponse {
  date: string;
  totalAsset: number;
  profitLoss: number;
  profitRate: number;
}

export interface PositionResponse {
  id: number;
  accountId: number;
  code: string;
  name: string;
  volume: number;
  costPrice: number;
  costAmount: number;
  currentPrice?: number;
  marketValue?: number;
  profitLoss?: number;
  profitLossRatio?: number;
}

export interface CreateAccountRequest {
  name: string;
  initialCash: number;
}

export const getAccount = (accountId?: number) => {
  return request.get<AccountResponse>('/account', { params: { accountId } });
};

export const getAccountList = () => {
  return request.get<AccountResponse[]>('/account/list');
};

export const createAccount = (data: CreateAccountRequest) => {
  return request.post<AccountResponse>('/account/create', null, { params: data });
};

export const getPositionList = (accountId?: number) => {
  return request.get<PositionResponse[]>('/account/positions', { params: { accountId } });
};

export const refreshAccount = (accountId: number) => {
  return request.post<void>('/account/refresh', null, { params: { accountId } });
};

export const deleteAccount = (accountId: number) => {
  return request.delete<void>(`/account/${accountId}`);
};

export const getAccountHistory = (accountId?: number) => {
  return request.get<AccountHistoryResponse[]>('/account/history', { params: { accountId } });
};