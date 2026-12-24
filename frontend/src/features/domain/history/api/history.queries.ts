import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { useUser } from 'features/auth';
import { CustomAxiosError } from 'features/errors';

import { HistoryPageDto, HistorySearchParams } from 'features/domain/history';

import { historyApi } from './history.api';
import { historyKeysFactory } from './history.keys';

export const useHistoryQuery = (
    params: HistorySearchParams,
    enabled = true,
): UseQueryResult<HistoryPageDto, CustomAxiosError> => {
    const { user } = useUser();
    return useQuery({
        queryKey: historyKeysFactory.histories(params, user?.currentRole),
        queryFn: () => historyApi.getAll(params),
        enabled: enabled && !!user?.currentRole,
        placeholderData: undefined,
    });
};
