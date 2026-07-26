import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { HistoryPageDto, HistorySearchParams } from 'features/domain/history';
import { CustomAxiosError } from 'features/errors';

import { historyApi } from './history.api';
import { historyKeysFactory } from './history.keys';

export const useHistoryQuery = (
    params: HistorySearchParams,
    enabled: boolean = true,
): UseQueryResult<HistoryPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: historyKeysFactory.histories(params),
        queryFn: () => historyApi.getAll(params),
        enabled,
    });
