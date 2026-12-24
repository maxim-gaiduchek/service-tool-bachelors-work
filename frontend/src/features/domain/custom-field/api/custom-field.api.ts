import { rootClient } from 'features/api';

import {
    CustomFieldDto,
    CustomFieldEntity,
    UpdateCustomFieldsDto,
} from 'features/domain/custom-field';

const URL = '/custom-fields';

export const customFieldApi = {
    getAll: async ({ entityType, entityId }: CustomFieldEntity) => {
        const { data } = await rootClient.get<CustomFieldDto[]>(
            `${URL}/${entityType}/${entityId}`,
        );
        return data;
    },

    update: async (
        { entityType, entityId }: CustomFieldEntity,
        dto: UpdateCustomFieldsDto,
    ) => {
        const { data } = await rootClient.put<CustomFieldDto[]>(
            `${URL}/${entityType}/${entityId}`,
            dto,
        );
        return data;
    },
};
