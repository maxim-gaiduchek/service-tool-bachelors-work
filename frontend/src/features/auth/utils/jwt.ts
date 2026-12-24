const EXPIRY_MARGIN_MS = 30 * 1000;

const readJwtExpiry = (token: string): number | undefined => {
    try {
        const payload = token.split('.')[1];
        if (!payload) {
            return undefined;
        }
        const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
        const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');
        const { exp } = JSON.parse(atob(padded)) as { exp?: unknown };
        return typeof exp === 'number' ? exp * 1000 : undefined;
    } catch {
        return undefined;
    }
};

export const isJwtExpiring = (token: string, now = Date.now()) => {
    const expiresAt = readJwtExpiry(token);
    return expiresAt !== undefined && expiresAt - EXPIRY_MARGIN_MS <= now;
};
