import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    WorkerDto,
    WorkersPageDto,
    WorkersSearchParams,
} from 'features/domain/worker';

import { workerApi } from './worker.api';
import { workerKeysFactory } from './worker.keys';

export const useWorkerQuery = (
    workerId: number | undefined,
): UseQueryResult<WorkerDto, CustomAxiosError> =>
    useQuery({
        queryKey: workerKeysFactory.worker(workerId),
        placeholderData: undefined,
        queryFn: () => workerApi.get(workerId!),
        enabled: !!workerId,
    });

export const useWorkersQuery = (
    params: WorkersSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<WorkersPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: workerKeysFactory.workers(params),
        queryFn: () => workerApi.getAll(params),
        enabled,
        refetchOnMount,
    });
