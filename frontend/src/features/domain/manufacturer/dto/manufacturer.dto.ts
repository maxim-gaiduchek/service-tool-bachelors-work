import { UnitType } from 'features/domain/unit';

export interface ManufacturerDto {
    id: number;
    name: string;
    unitType: UnitType;
    description?: string;
    deleted: boolean;
}
