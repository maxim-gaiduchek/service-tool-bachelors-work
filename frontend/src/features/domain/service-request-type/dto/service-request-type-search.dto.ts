import {
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

export type ServiceRequestTypesSortVariant = 'deleted' | BaseSortVariant;

export interface ServiceRequestTypesSearchParams extends BaseSearchParams<ServiceRequestTypesSortVariant> {
    deleted?: boolean | null;
}
