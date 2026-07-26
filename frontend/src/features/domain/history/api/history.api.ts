import { rootClient } from 'features/api';
import { HistoryPageDto, HistorySearchParams } from 'features/domain/history';

const URL = '/history';

export const historyApi = {
    getAll: async (params: HistorySearchParams) => {
        const { data } = await rootClient.get<HistoryPageDto>(URL, {
            params,
        });
        return data;
    },
};
