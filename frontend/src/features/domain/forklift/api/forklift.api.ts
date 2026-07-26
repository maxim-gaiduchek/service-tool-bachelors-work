import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateForkliftDto,
    ForkliftDto,
    ForkliftsPageDto,
    ForkliftsSearchParams,
    UpdateComponentsOfForkliftDto,
    UpdateForkliftDto,
} from 'features/domain/forklift';

const URL = '/forklifts';

export const forkliftApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ForkliftDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: ForkliftsSearchParams) => {
        const { data } = await rootClient.get<ForkliftsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateForkliftDto) => {
        const { data } = await rootClient.post<ForkliftDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateForkliftDto>) => {
        const { data } = await rootClient.put<ForkliftDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    updateComponents: async ({
        id,
        entity,
    }: UpdateEntity<UpdateComponentsOfForkliftDto>) => {
        const { data } = await rootClient.put<ForkliftDto>(
            `${URL}/${id}/components`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
