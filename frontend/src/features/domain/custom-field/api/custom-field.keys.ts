import { CustomFieldEntity } from 'features/domain/custom-field';
import { Role } from 'features/domain/user';

export const customFieldKeysFactory = {
    all: () => ['customFields'] as const,
    entity: ({ entityType, entityId }: CustomFieldEntity) =>
        [...customFieldKeysFactory.all(), entityType, entityId] as const,
    customFields: (entity: CustomFieldEntity, role: Role | undefined) =>
        [...customFieldKeysFactory.entity(entity), role] as const,
};
