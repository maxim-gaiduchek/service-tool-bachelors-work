import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';
import { LocationDto } from './location.dto';

export type LocationsSortVariant =
    | 'name'
    | 'address'
    | 'deleted'
    | 'region'
    | 'company'
    | BaseSortVariant;

export interface LocationsSearchParams extends BaseSearchParams<LocationsSortVariant> {
    name?: string;
    deleted?: boolean;
    address?: string;
    regionIds?: number[];
    companyIds?: number[];
}

export interface LocationsPageDto extends BasePageDto {
    locations: LocationDto[];
}
