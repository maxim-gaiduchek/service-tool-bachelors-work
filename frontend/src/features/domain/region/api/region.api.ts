import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateRegionDto,
    RegionDto,
    UpdateRegionDto,
} from 'features/domain/region';

const URL = '/regions';

export const regionApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<RegionDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async () => {
        const { data } = await rootClient.get<RegionDto[]>(URL);
        return data;
    },

    create: async (dto: CreateRegionDto) => {
        const { data } = await rootClient.post<RegionDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateRegionDto>) => {
        const { data } = await rootClient.put<RegionDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
