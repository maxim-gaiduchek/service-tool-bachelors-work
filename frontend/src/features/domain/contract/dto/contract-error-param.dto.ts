import {
    BaseEntityErrorParamDto,
    NamedBaseEntityErrorParamDto,
} from 'features/errors';

import { UnitOwnershipType } from 'features/domain/contract';

export interface ContractErrorParamDto extends BaseEntityErrorParamDto {
    contractNumber?: string;
    ownershipType?: UnitOwnershipType;
    contractStartDate?: string;
    contractEndDate?: string;
    description?: string;
    company?: NamedBaseEntityErrorParamDto;
}
