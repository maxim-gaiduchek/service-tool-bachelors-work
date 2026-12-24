import { BaseEntityWithNamesErrorParamDto } from 'features/errors';

import { ServiceRequestStatusGroup } from 'features/domain/service-request-status';

export interface ServiceRequestStatusErrorParamDto extends BaseEntityWithNamesErrorParamDto {
    statusGroup?: ServiceRequestStatusGroup;
    defaultFlag?: boolean;
    emergencyFlag?: boolean;
}
