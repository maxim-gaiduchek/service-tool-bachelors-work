import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import {
    ContactPeoplePageDto,
    ContactPeopleSearchParams,
    ContactPersonDto,
    CreateContactPersonDto,
    UpdateContactPersonDto,
} from 'features/domain/contact-person';

const URL = '/contact-people';

export const contactPersonApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<ContactPersonDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: ContactPeopleSearchParams) => {
        const { data } = await rootClient.get<ContactPeoplePageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateContactPersonDto) => {
        const { data } = await rootClient.post<ContactPersonDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateContactPersonDto>) => {
        const { data } = await rootClient.put<ContactPersonDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
