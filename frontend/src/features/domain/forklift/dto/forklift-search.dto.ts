import { UnitsSearchParams, UnitsSortVariant } from 'features/domain/unit';
import { BasePageDto } from 'features/search';

import { ForkliftDto } from './forklift.dto';

export type ForkliftsSortVariant = 'operatingHours' | UnitsSortVariant;

export interface ForkliftsSearchParams extends UnitsSearchParams<ForkliftsSortVariant> {
    operatingHoursMin?: number;
    operatingHoursMax?: number;
}

export interface ForkliftsPageDto extends BasePageDto {
    forklifts: ForkliftDto[];
}
