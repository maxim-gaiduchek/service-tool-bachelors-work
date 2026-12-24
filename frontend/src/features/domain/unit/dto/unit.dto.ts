import { ContractDto } from 'features/domain/contract';
import { CustomFieldDto } from 'features/domain/custom-field';
import { EquipmentTypeDto } from 'features/domain/equipment-type';
import { LocationDto } from 'features/domain/location';
import { ManufacturerDto } from 'features/domain/manufacturer';
import { ModelBaseInfoDto, ModelDto } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

export interface UnitDto {
    id: number;
    serialNumber: string;
    model: ModelDto;
    yearOfProduction: number;
    description?: string;
    deleted: boolean;
    type: UnitType;
    manufacturer: ManufacturerDto;
    equipmentType: EquipmentTypeDto;
    location: LocationDto;
    contract?: ContractDto;
    customFields?: CustomFieldDto[];
}

export interface UnitBaseInfoDto {
    id: number;
    serialNumber: string;
    model: ModelBaseInfoDto;
    type: UnitType;
    deleted: boolean;
}

export type UnitModelValue =
    | (Pick<ModelBaseInfoDto, 'name'> &
          Partial<Pick<ModelBaseInfoDto, 'id' | 'deleted'>>)
    | string;

export interface HistoryUnitBaseInfoDto extends Omit<UnitBaseInfoDto, 'model'> {
    model: UnitModelValue;
}

export interface UnitTitleInfo {
    serialNumber?: string;
    model?: UnitModelValue | null;
}

export interface UnitLinkInfo extends UnitTitleInfo {
    id: number;
    deleted?: boolean;
}
