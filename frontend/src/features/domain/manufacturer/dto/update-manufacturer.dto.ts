import { UnitType } from 'features/domain/unit';

export interface UpdateManufacturerDto {
    name: string;
    unitType: UnitType;
    description?: string;
}
