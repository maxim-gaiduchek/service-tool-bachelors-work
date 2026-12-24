import { HistorySearchParams } from 'features/domain/history';
import { Role } from 'features/domain/user';

export const historyKeysFactory = {
    all: () => ['histories'] as const,
    histories: (params: HistorySearchParams | undefined, role?: Role) =>
        [...historyKeysFactory.all(), params, role] as const,
    history: (id?: number) => ['history', id] as const,
};
