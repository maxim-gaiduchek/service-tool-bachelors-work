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
    ContractDto,
    CreateContractDto,
    UpdateContractDto,
    UpdateContractUnitsDto,
} from 'features/domain/contract';
import { historyKeysFactory } from 'features/domain/history';
import { getAllUnitsQueryKeys } from 'features/domain/unit';

import { contractApi } from './contract.api';
import { contractKeysFactory } from './contract.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    contract: ContractDto,
) => {
    queryClient.setQueryData(
        contractKeysFactory.contract(contract.id),
        contract,
    );
    queryClient.invalidateQueries({
        queryKey: contractKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
    invalidateQueryKeys(queryClient, getAllUnitsQueryKeys());
};

export const useContractCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<ContractDto, CustomAxiosError, CreateContractDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contractApi.create,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    UpdateEntity<UpdateContractDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contractApi.update,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractUpdateUnitsMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    UpdateEntity<UpdateContractUnitsDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contractApi.updateUnits,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractEndMutation = (
    meta?: MutationMeta,
): UseMutationResult<ContractDto, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contractApi.end,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: contractApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: contractKeysFactory.contract(id),
            });
            queryClient.invalidateQueries({
                queryKey: contractKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            invalidateQueryKeys(queryClient, getAllUnitsQueryKeys());
        },
    });
};
