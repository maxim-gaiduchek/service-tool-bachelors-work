import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { useUser } from 'features/auth';
import { CustomAxiosError } from 'features/errors';

import {
    CustomFieldDto,
    CustomFieldEntity,
} from 'features/domain/custom-field';

import { customFieldApi } from './custom-field.api';
import { customFieldKeysFactory } from './custom-field.keys';

export const useCustomFieldsQuery = (
    entity: CustomFieldEntity,
    enabled = true,
): UseQueryResult<CustomFieldDto[], CustomAxiosError> => {
    const { user } = useUser();
    return useQuery({
        queryKey: customFieldKeysFactory.customFields(
            entity,
            user?.currentRole,
        ),
        queryFn: () => customFieldApi.getAll(entity),
        enabled: enabled && !!user?.currentRole,
        placeholderData: undefined,
    });
};
