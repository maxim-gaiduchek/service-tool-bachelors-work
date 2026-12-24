import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { historyKeysFactory } from 'features/domain/history';
import {
    CreateUnitDocumentDto,
    UnitDocumentDto,
} from 'features/domain/unit/document';

import { unitDocumentApi } from './unit-document.api';
import { unitDocumentKeysFactory } from './unit-document.keys';

interface UnitDocumentCreateParams {
    unitId: number;
    dto: CreateUnitDocumentDto;
    file?: File;
}

export const useUnitDocumentCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    UnitDocumentDto,
    CustomAxiosError,
    UnitDocumentCreateParams
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: unitDocumentApi.create,
        onSuccess: (_, { unitId }) => {
            queryClient.invalidateQueries({
                queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};

export const useUnitDocumentDeleteMutation = (
    unitId: number,
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: unitDocumentApi.delete,
        onSuccess: () => {
            queryClient.invalidateQueries({
                queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
