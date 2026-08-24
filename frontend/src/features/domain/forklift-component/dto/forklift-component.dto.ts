import { UnitBaseInfoDto, UnitDto } from 'features/domain/unit';

export interface ForkliftComponentDto extends UnitDto {
    forklift?: UnitBaseInfoDto;
}
