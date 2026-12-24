import { hasAccess } from 'components/buttons';

import { useUser } from 'features/auth';

import {
    CustomFieldEntity,
    useCustomFieldsQuery,
} from 'features/domain/custom-field';
import { WORKER_ROLES } from 'features/domain/user';

export const useVisibleCustomFields = ({
    entityType,
    entityId,
}: CustomFieldEntity) => {
    const { user } = useUser();
    const isWorker = !!hasAccess(user, WORKER_ROLES);
    const canRead = entityType !== 'USER' || isWorker || user?.id === entityId;
    const query = useCustomFieldsQuery({ entityType, entityId }, canRead);
    return {
        query,
        visible: canRead && (isWorker || !!query.data?.length),
    };
};
