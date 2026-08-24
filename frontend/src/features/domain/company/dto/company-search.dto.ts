import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

import { CompanyDto } from './company.dto';

export type CompaniesSortVariant =
    | 'name'
    | 'address'
    | 'deleted'
    | BaseSortVariant;

export interface CompaniesSearchParams extends BaseSearchParams<CompaniesSortVariant> {
    name?: string;
    deleted?: boolean | null;
    address?: string;
}

export interface CompaniesPageDto extends BasePageDto {
    companies: CompanyDto[];
}
