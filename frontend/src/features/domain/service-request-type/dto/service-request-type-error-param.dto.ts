import { BaseEntityWithNamesErrorParamDto } from 'features/errors';

export interface ServiceRequestTypeErrorParamDto extends BaseEntityWithNamesErrorParamDto {
    emergencyFlag?: boolean;
}
