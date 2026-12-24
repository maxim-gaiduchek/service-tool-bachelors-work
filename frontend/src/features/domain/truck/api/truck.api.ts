import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';

import {
    CreateTruckDto,
    TruckDto,
    TrucksPageDto,
    TrucksSearchParams,
    UpdateAttachmentsOfTruckDto,
    UpdateTruckDto,
} from 'features/domain/truck';

const URL = '/trucks';

export const truckApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<TruckDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: TrucksSearchParams) => {
        const { data } = await rootClient.get<TrucksPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateTruckDto) => {
        const { data } = await rootClient.post<TruckDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateTruckDto>) => {
        const { data } = await rootClient.put<TruckDto>(`${URL}/${id}`, entity);
        return data;
    },

    updateComponents: async ({
        id,
        entity,
    }: UpdateEntity<UpdateAttachmentsOfTruckDto>) => {
        const { data } = await rootClient.put<TruckDto>(
            `${URL}/${id}/attachments`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
