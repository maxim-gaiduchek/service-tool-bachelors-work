import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    ContractDto,
    CreateContractDto,
    UpdateContractDto,
    UpdateContractUnitsDto,
} from 'features/domain/contract';
import { historyKeysFactory } from 'features/domain/history';
import { CustomAxiosError } from 'features/errors';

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
};

export const useContractCreateMutation = (): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    CreateContractDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contractApi.create,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractUpdateMutation = (): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    UpdateEntity<UpdateContractDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contractApi.update,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractUpdateUnitsMutation = (): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    UpdateEntity<UpdateContractUnitsDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contractApi.updateUnits,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractEndMutation = (): UseMutationResult<
    ContractDto,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: contractApi.end,
        onSuccess: (contract) => {
            updateCache(queryClient, contract);
        },
    });
};

export const useContractDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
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
        },
    });
};
