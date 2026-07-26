import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto } from 'features/common';
import {
    CreateUnitDocumentDto,
    UnitDocumentDto,
} from 'features/domain/unit/document';
import { CustomAxiosError } from 'features/errors';

import { unitDocumentApi } from './unit-document.api';
import { unitDocumentKeysFactory } from './unit-document.keys';

interface UnitDocumentCreateParams {
    unitId: number;
    dto: CreateUnitDocumentDto;
    file?: File;
}

export const useUnitDocumentCreateMutation = (): UseMutationResult<
    UnitDocumentDto,
    CustomAxiosError,
    UnitDocumentCreateParams
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: unitDocumentApi.create,
        onSuccess: (_, { unitId }) => {
            queryClient.invalidateQueries({
                queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
            });
        },
    });
};

export const useUnitDocumentDeleteMutation = (
    unitId: number,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: unitDocumentApi.delete,
        onSuccess: () => {
            queryClient.invalidateQueries({
                queryKey: unitDocumentKeysFactory.unitDocuments(unitId),
            });
        },
    });
};
