import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateLocationDto,
    LocationDto,
    LocationsPageDto,
    LocationsSearchParams,
    UpdateLocationDto,
} from 'features/domain/location';

const URL = '/regions/locations';

export const locationApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<LocationDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: LocationsSearchParams) => {
        const { data } = await rootClient.get<LocationsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateLocationDto) => {
        const { data } = await rootClient.post<LocationDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateLocationDto>) => {
        const { data } = await rootClient.put<LocationDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },

    request: async (params: LocationsSearchParams) => {
        return rootClient.get<LocationsPageDto>(URL, {
            params,
        });
    },
};
