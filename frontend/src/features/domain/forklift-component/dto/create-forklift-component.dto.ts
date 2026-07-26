import { CreateUnitDto } from 'features/domain/unit';

export interface CreateForkliftComponentDto extends CreateUnitDto {
    operatingHours?: number;
}
