import { ServiceRequestStatusGroup } from 'features/domain/service-request-status';
import { TranslationMap } from 'features/lang';

export interface CreateServiceRequestStatusDto {
    names: TranslationMap;
    statusGroup: ServiceRequestStatusGroup;
    descriptions?: TranslationMap;
    defaultFlag?: boolean;
    emergencyFlag?: boolean;
}
