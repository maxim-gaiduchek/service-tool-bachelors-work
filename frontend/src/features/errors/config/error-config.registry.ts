import { type ErrorCode, type ErrorConfig } from './error-config.types';

const codeToConfig = new Map<ErrorCode, ErrorConfig>();

const toCodes = (codes: ErrorConfig['codes']): ErrorCode[] =>
    Array.isArray(codes) ? codes : [codes];

export const registerErrorConfigs = (configs: ErrorConfig[]) => {
    configs.forEach((config) =>
        toCodes(config.codes).forEach((code) => {
            if (codeToConfig.has(code)) {
                console.warn(`Error config for ${code} is registered twice`);
            }
            codeToConfig.set(code, config);
        }),
    );
};

export const findErrorConfig = (code: ErrorCode): ErrorConfig | undefined =>
    codeToConfig.get(code);
