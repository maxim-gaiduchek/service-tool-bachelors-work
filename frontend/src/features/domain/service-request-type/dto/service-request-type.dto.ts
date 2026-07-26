import { ServiceRequestStatusGroup } from 'features/domain/service-request-status';
import { TranslationMap } from 'features/lang';

export interface ServiceRequestTypeDto {
    id: number;
    names: TranslationMap;
    statusGroup: ServiceRequestStatusGroup;
    descriptions?: TranslationMap;
    deleted: boolean;
    emergencyFlag: boolean;
}
