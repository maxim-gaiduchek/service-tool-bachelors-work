import {
    BaseEntityErrorParamDto,
    BaseEntityWithNamesErrorParamDto,
    NamedBaseEntityErrorParamDto,
} from 'features/errors';

import { ModelErrorParamDto } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

export interface UnitErrorParamDto extends BaseEntityErrorParamDto {
    serialNumber?: string;
    model?: ModelErrorParamDto;
    unitType?: UnitType;
    deleted?: boolean;
    manufacturer?: NamedBaseEntityErrorParamDto;
    equipmentType?: BaseEntityWithNamesErrorParamDto;
}
