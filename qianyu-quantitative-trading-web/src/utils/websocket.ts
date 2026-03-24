import type { RealtimeQuote } from '@/api/market';

/**
 * WebSocket消息类型
 */
export interface WebSocketMessage<T = unknown> {
    type: 'subscribe' | 'unsubscribe' | 'getQuote' | 'quote';
    code?: string;
    codes?: string[];
    data?: T;
}

/**
 * WebSocket服务
 */
class MarketWebSocketService {
    private ws: WebSocket | null = null;
    private url: string;
    private reconnectInterval: number = 3000;
    private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
    private isManualClose: boolean = false;
    private messageHandlers: Set<(message: WebSocketMessage<RealtimeQuote>) => void> = new Set();
    private connectionHandlers: Set<() => void> = new Set();
    private disconnectHandlers: Set<() => void> = new Set();

    constructor() {
        // 使用相对路径，通过Vite代理转发到后端
        const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        this.url = import.meta.env.DEV
            ? `${wsProtocol}//${window.location.host}/ws/market`
            : `${wsProtocol}//${window.location.host}/ws/market`;
    }

    /**
     * 连接WebSocket
     */
    connect(): Promise<void> {
        return new Promise((resolve, reject) => {
            if (this.ws?.readyState === WebSocket.OPEN) {
                resolve();
                return;
            }

            this.isManualClose = false;

            try {
                this.ws = new WebSocket(this.url);

                this.ws.onopen = () => {
                    this.connectionHandlers.forEach(handler => handler());
                    resolve();
                };

                this.ws.onmessage = (event) => {
                    try {
                        const message: WebSocketMessage<RealtimeQuote> = JSON.parse(event.data);
                        this.messageHandlers.forEach(handler => handler(message));
                    } catch (e) {
                        // ignore parse error
                    }
                };

                this.ws.onerror = () => {
                    // ignore error
                };

                this.ws.onclose = () => {
                    this.ws = null;

                    if (!this.isManualClose) {
                        this.scheduleReconnect();
                    }

                    this.disconnectHandlers.forEach(handler => handler());
                };
            } catch (error) {
                reject(error);
            }
        });
    }

    /**
     * 断开连接
     */
    disconnect(): void {
        this.isManualClose = true;
        if (this.reconnectTimer) {
            clearTimeout(this.reconnectTimer);
            this.reconnectTimer = null;
        }
        if (this.ws) {
            this.ws.close();
            this.ws = null;
        }
    }

    /**
     * 调度重连
     */
    private scheduleReconnect(): void {
        if (this.reconnectTimer) return;

        this.reconnectTimer = setTimeout(() => {
            this.reconnectTimer = null;
            this.connect().catch(() => {});
        }, this.reconnectInterval);
    }

    /**
     * 订阅股票行情
     */
    subscribe(codes: string[]): void {
        this.send({
            type: 'subscribe',
            codes
        });
    }

    /**
     * 取消订阅股票行情
     */
    unsubscribe(codes: string[]): void {
        this.send({
            type: 'unsubscribe',
            codes
        });
    }

    /**
     * 获取指定股票行情
     */
    getQuote(code: string): void {
        this.send({
            type: 'getQuote',
            code
        });
    }

    /**
     * 发送消息
     */
    private send(message: WebSocketMessage): void {
        if (this.ws?.readyState === WebSocket.OPEN) {
            this.ws.send(JSON.stringify(message));
        }
    }

    /**
     * 添加行情消息处理器
     */
    onMessage(handler: (message: WebSocketMessage<RealtimeQuote>) => void): () => void {
        this.messageHandlers.add(handler);
        return () => this.messageHandlers.delete(handler);
    }

    /**
     * 添加连接成功处理器
     */
    onConnect(handler: () => void): () => void {
        this.connectionHandlers.add(handler);
        return () => this.connectionHandlers.delete(handler);
    }

    /**
     * 添加断开连接处理器
     */
    onDisconnect(handler: () => void): () => void {
        this.disconnectHandlers.add(handler);
        return () => this.disconnectHandlers.delete(handler);
    }

    /**
     * 是否已连接
     */
    get isConnected(): boolean {
        return this.ws?.readyState === WebSocket.OPEN;
    }
}

// 导出单例
export const marketWebSocket = new MarketWebSocketService();
