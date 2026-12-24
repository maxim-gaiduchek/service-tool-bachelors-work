import react from '@vitejs/plugin-react';
import { defineConfig, loadEnv, type ProxyOptions } from 'vite';

const API_ENV_KEYS = [
    'VITE_API_ROOT',
    'VITE_API_SECURITY',
    'VITE_API_CHATS',
    'VITE_API_CHATS_WEBSOCKET',
];

const buildApiProxy = (env: Record<string, string>) => {
    const proxy: Record<string, ProxyOptions> = {};
    API_ENV_KEYS.forEach((key) => {
        const value = env[key];
        if (!value || !/^https?:\/\//.test(value)) {
            return;
        }
        const url = new URL(value);
        const apiPath = url.pathname.replace(/\/+$/, '');
        // `(/|$)`: SPA routes that only start like an API path stay in the app
        proxy[`^${apiPath}(/|$)`] = {
            target: url.origin,
            changeOrigin: false,
            ws: key === 'VITE_API_CHATS_WEBSOCKET',
        };
    });
    // `/chats/websocket` must match before `/chats`
    return Object.fromEntries(
        Object.entries(proxy).sort(([a], [b]) => b.length - a.length),
    );
};

export default defineConfig(({ mode }) => {
    const apiProxy = buildApiProxy(loadEnv(mode, process.cwd(), 'VITE_'));
    return {
        plugins: [react()],
        server: {
            port: 3000,
            strictPort: true,
            watch: {
                usePolling: true,
            },
            proxy: apiProxy,
        },
        preview: {
            proxy: apiProxy,
        },
        resolve: {
            tsconfigPaths: true,
        },
        define: {
            global: 'window',
        },
    };
});
