import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    ContractDto,
    ContractsPageDto,
    ContractsSearchParams,
} from 'features/domain/contract';

import { contractApi } from './contract.api';
import { contractKeysFactory } from './contract.keys';

export const useContractQuery = (
    contractId: number | undefined,
): UseQueryResult<ContractDto, CustomAxiosError> =>
    useQuery({
        queryKey: contractKeysFactory.contract(contractId),
        placeholderData: undefined,
        queryFn: () => contractApi.get(contractId!),
        enabled: !!contractId,
    });

export const useContractsQuery = (
    params: ContractsSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<ContractsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: contractKeysFactory.contracts(params),
        queryFn: () => contractApi.getAll(params),
        enabled,
        refetchOnMount,
    });
