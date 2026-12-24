import { NamedBaseEntityErrorParamDto } from 'features/errors';

import { ManufacturerErrorParamDto } from 'features/domain/manufacturer';

export interface ModelErrorParamDto extends NamedBaseEntityErrorParamDto {
    manufacturer?: ManufacturerErrorParamDto;
}
