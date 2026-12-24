import {
    BasePageDto,
    BaseSearchParams,
    BaseSortVariant,
} from 'features/search';

import { UnitOwnershipType } from 'features/domain/contract';

import { ContractDto } from './contract.dto';

export type ContractsSortVariant =
    | 'contractNumber'
    | 'ownershipType'
    | 'contractStartDate'
    | 'contractEndDate'
    | 'company'
    | BaseSortVariant;

export interface ContractsSearchParams extends BaseSearchParams<ContractsSortVariant> {
    contractNumber?: string;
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
