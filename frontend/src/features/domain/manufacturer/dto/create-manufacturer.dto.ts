import { UnitType } from 'features/domain/unit';

export interface CreateManufacturerDto {
    name: string;
    unitType: UnitType;
    description?: string;
}
