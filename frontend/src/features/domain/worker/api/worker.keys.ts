import { WorkersSearchParams } from 'features/domain/worker';

export const workerKeysFactory = {
    all: () => ['workers'] as const,
    workers: (params: WorkersSearchParams | undefined) =>
        [...workerKeysFactory.all(), params] as const,
    details: () => ['worker'] as const,
    worker: (id: number | undefined) =>
        [...workerKeysFactory.details(), id] as const,
};
