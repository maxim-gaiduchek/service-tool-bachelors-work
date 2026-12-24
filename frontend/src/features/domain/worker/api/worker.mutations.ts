import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { historyKeysFactory } from 'features/domain/history';
import { userKeysFactory } from 'features/domain/user';
import {
    CreateWorkerDto,
    UpdateWorkerDto,
    WorkerDto,
} from 'features/domain/worker';

import { workerApi } from './worker.api';
import { workerKeysFactory } from './worker.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    worker: WorkerDto,
) => {
    queryClient.setQueryData(workerKeysFactory.worker(worker.id), worker);
    queryClient.invalidateQueries({
        queryKey: workerKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
};

export const useWorkerCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<WorkerDto, CustomAxiosError, CreateWorkerDto> => {
    const queryClient = useQueryClient();

    return useMutation({
        meta,
        mutationFn: workerApi.create,
        onSuccess: (worker) => {
            updateCache(queryClient, worker);
        },
    });
};

export const useWorkerUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    WorkerDto,
    CustomAxiosError,
    UpdateEntity<UpdateWorkerDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: workerApi.update,
        onSuccess: (worker) => {
            updateCache(queryClient, worker);
        },
    });
};

export const useWorkerDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: workerApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.invalidateQueries({
                queryKey: workerKeysFactory.worker(id),
            });
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(id),
            });
            queryClient.invalidateQueries({
                queryKey: workerKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
