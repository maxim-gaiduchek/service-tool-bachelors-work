import { rootClient } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';

import {
    CompaniesPageDto,
    CompaniesSearchParams,
    CompanyDto,
    CreateCompanyDto,
    UpdateCompanyDto,
} from 'features/domain/company';

const URL = '/companies';

export const companyApi = {
    get: async (id: number) => {
        const { data } = await rootClient.get<CompanyDto>(`${URL}/${id}`);
        return data;
    },

    getAll: async (params: CompaniesSearchParams) => {
        const { data } = await rootClient.get<CompaniesPageDto>(URL, {
            params,
        });
        return data;
    },

    create: async (dto: CreateCompanyDto) => {
        const { data } = await rootClient.post<CompanyDto>(URL, dto);
        return data;
    },

    update: async ({ id, entity }: UpdateEntity<UpdateCompanyDto>) => {
        const { data } = await rootClient.put<CompanyDto>(
            `${URL}/${id}`,
            entity,
        );
        return data;
    },

    delete: async ({ id }: IdDto) => {
        await rootClient.delete(`${URL}/${id}`);
    },
};
