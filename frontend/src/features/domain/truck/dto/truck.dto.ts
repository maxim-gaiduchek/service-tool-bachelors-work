import { AttachmentDto } from 'features/domain/attachment';
import { CreateUnitDto, UnitDto, UpdateUnitDto } from 'features/domain/unit';

export interface TruckDto extends UnitDto {
    operatingHours: number;
    attachments?: AttachmentDto[];
}

export interface CreateTruckDto extends CreateUnitDto {
    operatingHours?: number;
}

export interface UpdateTruckDto extends UpdateUnitDto {
    operatingHours?: number;
}
