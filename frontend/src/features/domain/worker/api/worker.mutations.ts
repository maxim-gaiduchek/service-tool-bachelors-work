import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateWorkerDto,
    UpdateWorkerDto,
    WorkerDto,
} from 'features/domain/worker';
import { CustomAxiosError } from 'features/errors';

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
};

export const useWorkerCreateMutation = (): UseMutationResult<
    WorkerDto,
    CustomAxiosError,
    CreateWorkerDto
> => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: workerApi.create,
        onSuccess: (worker) => {
            updateCache(queryClient, worker);
        },
    });
};

export const useWorkerUpdateMutation = (): UseMutationResult<
    WorkerDto,
    CustomAxiosError,
    UpdateEntity<UpdateWorkerDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: workerApi.update,
        onSuccess: (worker) => {
            updateCache(queryClient, worker);
        },
    });
};

export const useWorkerDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: workerApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: workerKeysFactory.worker(id),
            });
            queryClient.invalidateQueries({
                queryKey: workerKeysFactory.all(),
            });
        },
    });
};
