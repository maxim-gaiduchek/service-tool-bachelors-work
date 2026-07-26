import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateForkliftComponentDto,
    ForkliftComponentDto,
    ForkliftComponentsPageDto,
    ForkliftComponentsSearchParams,
    UpdateForkliftComponentDto,
} from 'features/domain/forklift-component';

const URL = '/forklifts/components';

export const forkliftComponentApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ForkliftComponentDto>(
            `${URL}/${id}`,
        );
        return data;
    },

    getAll: async (params: ForkliftComponentsSearchParams) => {
        const { data } = await rootClient.get<ForkliftComponentsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateForkliftComponentDto) => {
        const { data } = await rootClient.post<ForkliftComponentDto>(URL, dto);
        return data;
    },

    update: async ({
        id,
        entity,
    }: UpdateEntity<UpdateForkliftComponentDto>) => {
        const { data } = await rootClient.put<ForkliftComponentDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
