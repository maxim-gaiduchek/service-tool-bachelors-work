import { WorkersSearchParams } from 'features/domain/worker';

export const workerKeysFactory = {
    all: () => ['workers'] as const,
    workers: (params: WorkersSearchParams | undefined) =>
        [...workerKeysFactory.all(), params] as const,
    worker: (id: number | undefined) => ['worker', id] as const,
};
