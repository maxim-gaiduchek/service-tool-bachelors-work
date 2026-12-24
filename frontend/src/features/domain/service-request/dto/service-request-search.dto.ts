import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

import { ServiceRequestStatusGroup } from 'features/domain/service-request-status';

import { ServiceRequestDto } from './service-request.dto';

export type ServiceRequestsSortVariant =
    | 'preferredExecutionDateTime'
    | 'requestType'
    | 'requestStatus'
    | 'requestStatusGroup'
    | 'unit'
    | 'createdByContactPerson'
    | BaseSortVariant;

export interface ServiceRequestsSearchParams extends BaseSearchParams<ServiceRequestsSortVariant> {
    preferredExecutionDateMin?: string;
    preferredExecutionDateMax?: string;
    preferredExecutionTimeMin?: string;
    preferredExecutionTimeMax?: string;
    requestTypeIds?: number[];
    requestStatusIds?: number[];
    requestStatusGroups?: ServiceRequestStatusGroup[];
    unitIds?: number[];
    locationIds?: number[];
    regionIds?: number[];
    companyIds?: number[];
    createdByContactPersonIds?: number[];
}

export interface ServiceRequestsPageDto extends BasePageDto {
    serviceRequests: ServiceRequestDto[];
}
