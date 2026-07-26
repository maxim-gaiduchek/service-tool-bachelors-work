import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    WorkerDto,
    WorkersPageDto,
    WorkersSearchParams,
} from 'features/domain/worker';
import { CustomAxiosError } from 'features/errors';

import { workerApi } from './worker.api';
import { workerKeysFactory } from './worker.keys';

export const useWorkerQuery = (
    workerId: number | undefined,
): UseQueryResult<WorkerDto, CustomAxiosError> =>
    useQuery({
        queryKey: workerKeysFactory.worker(workerId),
        queryFn: () => workerApi.get(workerId!),
        enabled: !!workerId,
    });

export const useWorkersQuery = (
    params: WorkersSearchParams,
): UseQueryResult<WorkersPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: workerKeysFactory.workers(params),
        queryFn: () => workerApi.getAll(params),
    });
