import {
    type MutationMeta,
    type QueryKey,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { attachmentKeysFactory } from 'features/domain/attachment';
import {
    CustomFieldDto,
    CustomFieldEntity,
    CustomFieldEntityType,
    UpdateCustomFieldsDto,
} from 'features/domain/custom-field';
import { historyKeysFactory } from 'features/domain/history';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { truckKeysFactory } from 'features/domain/truck';

import { customFieldApi } from './custom-field.api';
import { customFieldKeysFactory } from './custom-field.keys';

const getEntityListsQueryKeys = (
    entityType: CustomFieldEntityType,
): QueryKey[] => {
    switch (entityType) {
        case 'UNIT':
            return [truckKeysFactory.all(), attachmentKeysFactory.all()];
        case 'SERVICE_REQUEST':
            return [serviceRequestKeysFactory.all()];
        default:
            return [];
    }
};

export const useCustomFieldsUpdateMutation = (
    entity: CustomFieldEntity,
    meta?: MutationMeta,
): UseMutationResult<
    CustomFieldDto[],
    CustomAxiosError,
    UpdateCustomFieldsDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: (dto) => customFieldApi.update(entity, dto),
        onSuccess: () =>
            Promise.all([
                queryClient.invalidateQueries({
                    queryKey: customFieldKeysFactory.entity(entity),
                }),
                queryClient.invalidateQueries({
                    queryKey: historyKeysFactory.all(),
                }),
                ...getEntityListsQueryKeys(entity.entityType).map((queryKey) =>
                    queryClient.invalidateQueries({ queryKey }),
                ),
            ]),
    });
};
