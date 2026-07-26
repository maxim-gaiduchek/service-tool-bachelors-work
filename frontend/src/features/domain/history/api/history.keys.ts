import { HistorySearchParams } from 'features/domain/history';

export const historyKeysFactory = {
    all: () => ['histories'] as const,
    histories: (params: HistorySearchParams | undefined) =>
        [...historyKeysFactory.all(), params] as const,
    history: (id?: number) => ['history', id] as const,
};
