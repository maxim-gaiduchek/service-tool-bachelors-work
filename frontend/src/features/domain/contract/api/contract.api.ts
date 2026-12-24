import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';

import {
    ContractDto,
    ContractsPageDto,
    ContractsSearchParams,
    CreateContractDto,
    UpdateContractDto,
    UpdateContractUnitsDto,
} from 'features/domain/contract';

const URL = '/companies/contracts';

export const contractApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ContractDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: ContractsSearchParams) => {
        const { data } = await rootClient.get<ContractsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateContractDto) => {
        const { data } = await rootClient.post<ContractDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateContractDto>) => {
        const { data } = await rootClient.put<ContractDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    updateUnits: async ({
        id,
        entity,
    }: UpdateEntity<UpdateContractUnitsDto>) => {
        const { data } = await rootClient.put<ContractDto>(
            `${URL}/${id}/units`,
            entity,
        );
        return data;
    },

    end: async ({ id }: IdDto) => {
        const { data } = await rootClient.put<ContractDto>(`${URL}/${id}`);
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
