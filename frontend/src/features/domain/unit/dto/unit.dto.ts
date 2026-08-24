import { ContractDto } from 'features/domain/contract';
import { EquipmentTypeDto } from 'features/domain/equipment-type';
import { LocationDto } from 'features/domain/location';
import { ManufacturerDto } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

export interface UnitDto {
    id: number;
    serialNumber: string;
    model: string;
    yearOfProduction: number;
    description?: string;
    deleted: boolean;
    type: UnitType;
    manufacturer: ManufacturerDto;
    equipmentType: EquipmentTypeDto;
    location: LocationDto;
    contract?: ContractDto;
}

export interface UnitBaseInfoDto {
    id: number;
    serialNumber: string;
    model: string;
    type: UnitType;
    deleted: boolean;
}
