import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateEquipmentTypeDto,
    EquipmentTypeDto,
    EquipmentTypesSearchParams,
    UpdateEquipmentTypeDto,
} from 'features/domain/equipment-type';

const URL = '/general/units/equipment-types';

export const equipmentTypeApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<EquipmentTypeDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params?: EquipmentTypesSearchParams) => {
        const { data } = await rootClient.get<EquipmentTypeDto[]>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateEquipmentTypeDto) => {
        const { data } = await rootClient.post<EquipmentTypeDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateEquipmentTypeDto>) => {
        const { data } = await rootClient.put<EquipmentTypeDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
