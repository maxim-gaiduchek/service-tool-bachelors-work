import { BasePageDto } from 'features/search';

import { UnitsSearchParams, UnitsSortVariant } from 'features/domain/unit';

import { TruckDto } from './truck.dto';

export type TrucksSortVariant = 'operatingHours' | UnitsSortVariant;

export interface TrucksSearchParams extends UnitsSearchParams<TrucksSortVariant> {
    operatingHoursMin?: number;
    operatingHoursMax?: number;
}

export interface TrucksPageDto extends BasePageDto {
    trucks: TruckDto[];
}
