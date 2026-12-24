import { IdDto } from 'features/common';

import { CompanyDto } from 'features/domain/company';
import { UnitOwnershipType } from 'features/domain/contract';
import { CustomFieldDto } from 'features/domain/custom-field';
import { UnitDto } from 'features/domain/unit';

export interface ContractDto {
    id: number;
    createdAt: string;
    contractNumber: string;
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: CompanyDto;
    units?: UnitDto[];
}

export interface CreateContractDto {
    contractNumber: string;
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: IdDto;
    customFields?: CustomFieldDto[];
}

export interface UpdateContractDto {
    contractNumber: string;
    ownershipType: UnitOwnershipType;
    contractStartDate: string;
    contractEndDate?: string;
    description?: string;
    company: IdDto;
    customFields?: CustomFieldDto[];
}

export interface UpdateContractUnitsDto {
    units: IdDto[];
}
