import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateManufacturerDto,
    ManufacturerDto,
    ManufacturersSearchParams,
    UpdateManufacturerDto,
} from 'features/domain/manufacturer';

const URL = '/general/units/manufacturers';

export const manufacturerApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ManufacturerDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params?: ManufacturersSearchParams) => {
        const { data } = await rootClient.get<ManufacturerDto[]>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateManufacturerDto) => {
        const { data } = await rootClient.post<ManufacturerDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateManufacturerDto>) => {
        const { data } = await rootClient.put<ManufacturerDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
