import { rootClient } from 'features/api';
import { UpdateEntity } from 'features/common';
import {
    CloseServiceRequestDto,
    CreateEmergencyServiceRequestDto,
    CreateServiceRequestDto,
    ServiceRequestDto,
    ServiceRequestsPageDto,
    ServiceRequestsSearchParams,
    UpdateServiceRequestDto,
    UpdateServiceRequestStatusDto,
} from 'features/domain/service-request';

const URL = '/service-requests';

export const serviceRequestApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ServiceRequestDto>(
            `${URL}/${id}`,
        );
        return data;
    },

    getAll: async (params: ServiceRequestsSearchParams) => {
        const { data } = await rootClient.get<ServiceRequestsPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateServiceRequestDto) => {
        const { data } = await rootClient.post<ServiceRequestDto>(URL, dto);
        return data;
    },

    createEmergency: async (dto: CreateEmergencyServiceRequestDto) => {
        const { data } = await rootClient.post<ServiceRequestDto>(
            `${URL}/emergencies`,
            dto,
        );
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateServiceRequestDto>) => {
        const { data } = await rootClient.put<ServiceRequestDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    close: async ({ id, entity }: UpdateEntity<CloseServiceRequestDto>) => {
        const { data } = await rootClient.put<ServiceRequestDto>(
            `${URL}/${id}/close`,
            entity,
        );
        return data;
    },

    updateStatus: async ({
        id,
        entity,
    }: UpdateEntity<UpdateServiceRequestStatusDto>) => {
        const { data } = await rootClient.put<ServiceRequestDto>(
            `${URL}/${id}/statuses`,
            entity,
        );
        return data;
    },
};
