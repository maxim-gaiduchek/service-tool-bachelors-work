import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { invalidateQueryKeys } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CompanyDto,
    CreateCompanyDto,
    UpdateCompanyDto,
} from 'features/domain/company';
import { contactPersonKeysFactory } from 'features/domain/contact-person';
import { contractKeysFactory } from 'features/domain/contract';
import { historyKeysFactory } from 'features/domain/history';
import { locationKeysFactory } from 'features/domain/location';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { getAllUnitsQueryKeys } from 'features/domain/unit';

import { companyApi } from './company.api';
import { companyKeysFactory } from './company.keys';

const getCompanyDependentQueryKeys = () => [
    ...getAllUnitsQueryKeys(),
    contractKeysFactory.all(),
    contractKeysFactory.details(),
    locationKeysFactory.all(),
    locationKeysFactory.details(),
    contactPersonKeysFactory.all(),
    contactPersonKeysFactory.details(),
    serviceRequestKeysFactory.all(),
    serviceRequestKeysFactory.details(),
];

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    company: CompanyDto,
) => {
    queryClient.setQueryData(companyKeysFactory.company(company.id), company);
    queryClient.invalidateQueries({
        queryKey: companyKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
    invalidateQueryKeys(queryClient, getCompanyDependentQueryKeys());
};

export const useCompanyCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<CompanyDto, CustomAxiosError, CreateCompanyDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: companyApi.create,
        onSuccess: (company) => {
            updateCache(queryClient, company);
        },
    });
};

export const useCompanyUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    CompanyDto,
    CustomAxiosError,
    UpdateEntity<UpdateCompanyDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: companyApi.update,
        onSuccess: (company) => {
            updateCache(queryClient, company);
        },
    });
};

export const useCompanyDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: companyApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: companyKeysFactory.company(id),
            });
            queryClient.invalidateQueries({
                queryKey: companyKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            invalidateQueryKeys(queryClient, getCompanyDependentQueryKeys());
        },
    });
};
