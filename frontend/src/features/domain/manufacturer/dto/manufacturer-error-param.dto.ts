import { NamedBaseEntityErrorParamDto } from 'features/errors';

import { UnitType } from 'features/domain/unit';

export interface ManufacturerErrorParamDto extends NamedBaseEntityErrorParamDto {
    unitType?: UnitType;
}
