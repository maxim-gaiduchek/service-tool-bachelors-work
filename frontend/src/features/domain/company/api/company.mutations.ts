import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CompanyDto,
    CreateCompanyDto,
    UpdateCompanyDto,
} from 'features/domain/company';
import { CustomAxiosError } from 'features/errors';

import { companyApi } from './company.api';
import { companyKeysFactory } from './company.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    company: CompanyDto,
) => {
    queryClient.setQueryData(companyKeysFactory.company(company.id), company);
    queryClient.invalidateQueries({
        queryKey: companyKeysFactory.all(),
    });
};

export const useCompanyCreateMutation = (): UseMutationResult<
    CompanyDto,
    CustomAxiosError,
    CreateCompanyDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: companyApi.create,
        onSuccess: (company) => {
            updateCache(queryClient, company);
        },
    });
};

export const useCompanyUpdateMutation = (): UseMutationResult<
    CompanyDto,
    CustomAxiosError,
    UpdateEntity<UpdateCompanyDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: companyApi.update,
        onSuccess: (company) => {
            updateCache(queryClient, company);
        },
    });
};

export const useCompanyDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: companyApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: companyKeysFactory.company(id),
            });
            queryClient.invalidateQueries({
                queryKey: companyKeysFactory.all(),
            });
        },
    });
};
