import { authApi } from 'features/auth';

let csrfInitializationPromise: Promise<void> | undefined;

const hasCsrfCookie = () =>
    typeof document !== 'undefined' &&
    document.cookie
        .split(';')
        .some((cookie) => cookie.trim().startsWith('XSRF-TOKEN='));

interface CsrfInitializationOptions {
    force?: boolean;
}

export const initializeCsrfToken = ({
    force = false,
}: CsrfInitializationOptions = {}): Promise<void> => {
    if (!force && hasCsrfCookie()) {
        return Promise.resolve();
    }
    csrfInitializationPromise ??= authApi
        .csrf()
        .then(() => undefined)
        .finally(() => {
            csrfInitializationPromise = undefined;
        });
    return csrfInitializationPromise;
};
