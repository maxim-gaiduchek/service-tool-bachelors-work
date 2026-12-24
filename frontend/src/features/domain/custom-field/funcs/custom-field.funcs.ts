import { CustomFieldEntityType } from 'features/domain/custom-field/types';
import {
    COMPANY_MANAGEMENT_ROLES,
    REFERENCE_DATA_MANAGEMENT_ROLES,
    Role,
    SERVICE_REQUEST_PROCESSING_ROLES,
    UNIT_MANAGEMENT_ROLES,
    USER_MANAGEMENT_ROLES,
} from 'features/domain/user';

const buildManagementRoles = (): Record<CustomFieldEntityType, Role[]> => ({
    COMPANY: COMPANY_MANAGEMENT_ROLES,
    CONTRACT: COMPANY_MANAGEMENT_ROLES,
    REGION: REFERENCE_DATA_MANAGEMENT_ROLES,
    LOCATION: REFERENCE_DATA_MANAGEMENT_ROLES,
    USER: USER_MANAGEMENT_ROLES,
    UNIT: UNIT_MANAGEMENT_ROLES,
    SERVICE_REQUEST: SERVICE_REQUEST_PROCESSING_ROLES,
});

export const getCustomFieldsManagementRoles = (
    entityType: CustomFieldEntityType,
) => buildManagementRoles()[entityType];
