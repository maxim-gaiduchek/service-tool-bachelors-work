import { UnitOwnershipType } from 'features/domain/contract';
import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

import { ContractDto } from './contract.dto';

export type ContractsSortVariant =
    | 'ownershipType'
    | 'contractStartDate'
    | 'contractEndDate'
    | 'company'
    | BaseSortVariant;

export interface ContractsSearchParams extends BaseSearchParams<ContractsSortVariant> {
    ownershipTypes?: UnitOwnershipType[];
    contractStartDateMin?: string;
    contractStartDateMax?: string;
    contractEndDateMin?: string;
    contractEndDateMax?: string;
    companyIds?: number[];
}

export interface ContractsPageDto extends BasePageDto {
    contracts: ContractDto[];
}
