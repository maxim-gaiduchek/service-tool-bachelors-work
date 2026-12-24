import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';

import {
    CreateModelDto,
    ModelDto,
    ModelsSearchParams,
    UpdateModelDto,
} from 'features/domain/model';

const URL = '/general/units/models';

export const modelApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ModelDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params?: ModelsSearchParams) => {
        const { data } = await rootClient.get<ModelDto[]>(URL, { params });
        return data;
    },

    create: async (dto: CreateModelDto) => {
        const { data } = await rootClient.post<ModelDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateModelDto>) => {
        const { data } = await rootClient.put<ModelDto>(`${URL}/${id}`, entity);
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
