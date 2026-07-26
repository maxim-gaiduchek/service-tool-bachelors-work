import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateServiceRequestStatusDto,
    ServiceRequestStatusDto,
    ServiceRequestStatusesSearchParams,
    UpdateServiceRequestStatusDefaultDto,
    UpdateServiceRequestStatusDto,
    UpdateServiceRequestStatusEmergencyDto,
} from 'features/domain/service-request-status';

const BASE_URL = '/general/service-requests/statuses';

export const serviceRequestStatusApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ServiceRequestStatusDto>(
            `${BASE_URL}/${id}`,
        );
        return data;
    },

    getAll: async (params?: ServiceRequestStatusesSearchParams) => {
        const { data } = await rootClient.get<ServiceRequestStatusDto[]>(
            BASE_URL,
            {
                params,
            },
        );
        return data;
    },

    create: async (dto: CreateServiceRequestStatusDto) => {
        const { data } = await rootClient.post<ServiceRequestStatusDto>(
            BASE_URL,
            dto,
        );
        return data;
    },

    update: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestStatusDto>) => {
        const { data } = await rootClient.put<ServiceRequestStatusDto>(
            `${BASE_URL}/${id}`,
            entity,
        );
        return data;
    },

    updateDefaultFlag: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestStatusDefaultDto>) => {
        const { data } = await rootClient.put<ServiceRequestStatusDto>(
            `${BASE_URL}/${id}/default`,
            entity,
        );
        return data;
    },

    updateEmergencyFlag: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestStatusEmergencyDto>) => {
        const { data } = await rootClient.put<ServiceRequestStatusDto>(
            `${BASE_URL}/${id}/emergency`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${BASE_URL}/${id}`);
    },
};
