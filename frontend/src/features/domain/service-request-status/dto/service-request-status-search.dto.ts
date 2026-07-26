import { BaseSearchParams, BaseSortVariant } from 'features/search';

export type ServiceRequestStatusesSortVariant = 'deleted' | BaseSortVariant;

export interface ServiceRequestStatusesSearchParams extends BaseSearchParams<ServiceRequestStatusesSortVariant> {
    deleted?: boolean | null;
}
