import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    CompaniesPageDto,
    CompaniesSearchParams,
    CompanyDto,
} from 'features/domain/company';
import { CustomAxiosError } from 'features/errors';

import { companyApi } from './company.api';
import { companyKeysFactory } from './company.keys';

export const useCompanyQuery = (
    companyId: number | undefined,
): UseQueryResult<CompanyDto, CustomAxiosError> =>
    useQuery({
        queryKey: companyKeysFactory.company(companyId),
        queryFn: () => companyApi.get(companyId!),
        enabled: !!companyId,
    });

export const useCompaniesQuery = (
    params: CompaniesSearchParams,
): UseQueryResult<CompaniesPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: companyKeysFactory.companies(params),
        queryFn: () => companyApi.getAll(params),
    });
