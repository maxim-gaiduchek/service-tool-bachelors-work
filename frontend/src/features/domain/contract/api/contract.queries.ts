import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    ContractDto,
    ContractsPageDto,
    ContractsSearchParams,
} from 'features/domain/contract';
import { CustomAxiosError } from 'features/errors';

import { contractApi } from './contract.api';
import { contractKeysFactory } from './contract.keys';

export const useContractQuery = (
    contractId: number | undefined,
): UseQueryResult<ContractDto, CustomAxiosError> =>
    useQuery({
        queryKey: contractKeysFactory.contract(contractId),
        queryFn: () => contractApi.get(contractId!),
        enabled: !!contractId,
    });

export const useContractsQuery = (
    params: ContractsSearchParams,
    enabled = true,
): UseQueryResult<ContractsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: contractKeysFactory.contracts(params),
        queryFn: () => contractApi.getAll(params),
        enabled,
    });
