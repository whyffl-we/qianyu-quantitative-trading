import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios';
import { ElMessage } from 'element-plus';

// 蛇形转驼峰
function snakeToCamel(str: string): string {
  return str.replace(/_([a-z])/g, (_, letter) => letter.toUpperCase());
}

// 驼峰转蛇形
function camelToSnake(str: string): string {
  return str.replace(/[A-Z]/g, (letter) => `_${letter.toLowerCase()}`);
}

// 递归转换对象键
function transformKeys<T>(obj: T, transformer: (key: string) => string): T {
  if (obj === null || obj === undefined) {
    return obj;
  }
  if (Array.isArray(obj)) {
    return obj.map((item) => transformKeys(item, transformer)) as T;
  }
  if (typeof obj === 'object') {
    const result: Record<string, unknown> = {};
    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const camelKey = transformer(key);
        result[camelKey] = transformKeys((obj as Record<string, unknown>)[key], transformer);
      }
    }
    return result as T;
  }
  return obj;
}

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    if (config.data) {
      config.data = transformKeys(config.data, camelToSnake);
    }
    // 注意：不对 params 进行驼峰转蛇形转换，因为后端 @RequestParam 使用精确参数名
    // if (config.params) {
    //   config.params = transformKeys(config.params, camelToSnake);
    // }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data;
    if (res.code !== undefined && res.code !== 0) {
      ElMessage.error(res.msg || '请求失败');
      return Promise.reject(new Error(res.msg || '请求失败'));
    }
    if (res.data !== undefined) {
      // 返回包含转换后数据的响应，保持结构一致
      return {
        ...response,
        data: transformKeys(res.data, snakeToCamel),
      };
    }
    return response;
  },
  (error) => {
    ElMessage.error(error.message || '网络请求失败');
    return Promise.reject(error);
  }
);

export default request;