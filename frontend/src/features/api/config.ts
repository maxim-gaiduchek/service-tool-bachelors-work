const toSameOriginUrl = (
    configuredUrl: string | undefined,
    defaultPath: string,
) => {
    const path = configuredUrl
        ? new URL(configuredUrl, window.location.origin).pathname
        : defaultPath;
    return `${window.location.origin}${path.replace(/\/+$/, '')}`;
};

export const API = {
    ROOT: toSameOriginUrl(import.meta.env.VITE_API_ROOT, '/root'),
    SECURITY: toSameOriginUrl(import.meta.env.VITE_API_SECURITY, '/security'),
    CHATS: toSameOriginUrl(import.meta.env.VITE_API_CHATS, '/chats'),
    CHATS_WEBSOCKET: toSameOriginUrl(
        import.meta.env.VITE_API_CHATS_WEBSOCKET,
        '/chats/websocket',
    ),
};
