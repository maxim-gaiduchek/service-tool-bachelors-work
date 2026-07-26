import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateWorkerDto,
    UpdateWorkerDto,
    WorkerDto,
    WorkersPageDto,
    WorkersSearchParams,
} from 'features/domain/worker';

const URL = '/workers';

export const workerApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<WorkerDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: WorkersSearchParams) => {
        const { data } = await rootClient.get<WorkersPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateWorkerDto) => {
        const { data } = await rootClient.post<WorkerDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateWorkerDto>) => {
        const { data } = await rootClient.put<WorkerDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
