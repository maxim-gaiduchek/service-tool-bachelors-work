import { IdDto } from 'features/common';
import { CompanyDto } from 'features/domain/company';
import { UnitOwnershipType } from 'features/domain/contract';

export interface ContractDto {
    id: number;
    createdAt: string;
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: CompanyDto;
}

export interface CreateContractDto {
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: IdDto;
}

export interface UpdateContractDto {
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: IdDto;
}
