import { UpdateUnitDto } from 'features/domain/unit';

export interface UpdateForkliftComponentDto extends UpdateUnitDto {
    operatingHours?: number;
}
