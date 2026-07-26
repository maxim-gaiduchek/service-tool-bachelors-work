import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateServiceRequestTypeDto,
    ServiceRequestTypesSearchParams,
    UpdateServiceRequestTypeDto,
} from 'features/domain/service-request-type';
import { ServiceRequestTypeDto } from 'features/domain/service-request-type/dto';

const URL = '/general/service-requests/types';

type UpdateServiceRequestTypeEmergencyFlagDto = Pick<
    UpdateServiceRequestTypeDto,
    'emergencyFlag'
>;

export const serviceRequestTypeApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ServiceRequestTypeDto>(
            `${URL}/${id}`,
        );
        return data;
    },

    getAll: async (params?: ServiceRequestTypesSearchParams) => {
        const { data } = await rootClient.get<ServiceRequestTypeDto[]>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateServiceRequestTypeDto) => {
        const { data } = await rootClient.post<ServiceRequestTypeDto>(URL, dto);
        return data;
    },

    update: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestTypeDto>) => {
        const { data } = await rootClient.put<ServiceRequestTypeDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    updateEmergencyFlag: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestTypeEmergencyFlagDto>) => {
        const { data } = await rootClient.put<ServiceRequestTypeDto>(
            `${URL}/${id}/emergency`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
