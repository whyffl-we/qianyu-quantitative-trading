import request from '@/utils/request';
import type { PageRequest, PageResponse } from './index';

export interface StrategyResponse {
  id: number;
  name: string;
  type: string;
  config: string;
  status: number;
  description: string;
  createdTime: string;
  updatedTime: string;
}

export interface CreateStrategyRequest {
  name: string;
  type: string;
  config: string;
  description?: string;
  status?: number;
}

export interface UpdateStrategyRequest {
  id: number;
  name?: string;
  type?: string;
  config?: string;
  description?: string;
  status?: number;
}

export const getStrategyPage = (pageRequest: PageRequest) => {
  return request.post<PageResponse<StrategyResponse>>('/strategy/page', pageRequest);
};

export const getStrategyList = () => {
  return request.get<StrategyResponse[]>('/strategy');
};

export const getStrategyById = (id: number) => {
  return request.get<StrategyResponse>(`/strategy/${id}`);
};

export const createStrategy = (data: CreateStrategyRequest) => {
  return request.post<StrategyResponse>('/strategy', data);
};

export const updateStrategy = (data: UpdateStrategyRequest) => {
  return request.put<StrategyResponse>('/strategy', data);
};

export const deleteStrategy = (id: number) => {
  return request.delete<void>('/strategy', { params: { id } });
};

export const enableStrategy = (id: number) => {
  return request.post<void>(`/strategy/${id}/enable`);
};

export const disableStrategy = (id: number) => {
  return request.post<void>(`/strategy/${id}/disable`);
};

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

export const screenStrategy = (strategyId: number, stockCount: number = 10) => {
  return request.post<SignalResponse[]>('/strategy/screen', null, {
    params: { strategyId, stockCount },
  });
};

export const generateStrategy = (input: string) => {
  return request.post<StrategyResponse>('/strategy/generate', { input });
};

/**
 * 流式生成策略 - 打字机效果
 * @param input 用户输入
 * @param onMessage 收到消息的回调
 * @param onDone 完成回调
 * @param onError 错误回调
 */
export const generateStrategyStream = (
  input: string,
  onMessage: (text: string) => void,
  onDone: () => void,
  onError: (error: string) => void
) => {
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
  const url = `${baseURL}/api/strategy/generate/stream`;

  fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ input }),
  })
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      const reader = response.body?.getReader();
      if (!reader) {
        throw new Error('No response body');
      }
      const decoder = new TextDecoder();
      let buffer = '';

      const processLine = (line: string) => {
        // 跳过空行和event行
        if (!line || line.startsWith('event:')) {
          return false;
        }

        // 提取 data: 后面的内容
        if (line.startsWith('data:')) {
          const dataContent = line.slice(5).trim();

          // 检查结束标志
          if (dataContent === '[DONE]') {
            onDone();
            return true;
          }

          // 直接把data内容当作Base64解码
          if (dataContent) {
            try {
              // 使用TextDecoder正确解码UTF-8字符
              const binary = atob(dataContent);
              const bytes = new Uint8Array(binary.length);
              for (let i = 0; i < binary.length; i++) {
                bytes[i] = binary.charCodeAt(i);
              }
              const decoded = new TextDecoder('utf-8').decode(bytes);
              onMessage(decoded);
            } catch {
              // 解码失败，忽略
            }
          }
        }
        return false;
      };

      const read = () => {
        reader.read().then(({ done, value }) => {
          if (done) {
            // 流结束时处理buffer中剩余的数据
            if (buffer.trim()) {
              console.log('Stream ended, processing remaining buffer:', buffer);
              processLine(buffer.trim());
            }
            return;
          }

          buffer += decoder.decode(value, { stream: true });

          // 按换行符分割处理每一行
          let lines = buffer.split('\n');
          // 最后一行可能是未完成的，保持在buffer中
          buffer = lines.pop() || '';

          for (const line of lines) {
            console.log('Processing line:', line.length > 100 ? line.substring(0, 100) + '...' : line);
            if (processLine(line)) {
              return; // 已收到DONE
            }
          }

          read();
        });
      };

      read();
    })
    .catch((error) => {
      onError(error.message || '请求失败');
    });
};