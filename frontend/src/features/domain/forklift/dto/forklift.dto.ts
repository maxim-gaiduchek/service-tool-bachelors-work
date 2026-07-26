import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { CreateUnitDto, UnitDto, UpdateUnitDto } from 'features/domain/unit';

export interface ForkliftDto extends UnitDto {
    operatingHours: number;
    components?: ForkliftComponentDto[];
}

export interface CreateForkliftDto extends CreateUnitDto {
    operatingHours?: number;
}

export interface UpdateForkliftDto extends UpdateUnitDto {
    operatingHours?: number;
}
