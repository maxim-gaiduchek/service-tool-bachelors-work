import {
    CreateUnitDto,
    UnitBaseInfoDto,
    UnitDto,
    UpdateUnitDto,
} from 'features/domain/unit';

export interface AttachmentDto extends UnitDto {
    truck?: UnitBaseInfoDto;
}

export interface CreateAttachmentDto extends CreateUnitDto {}

export interface UpdateAttachmentDto extends UpdateUnitDto {}
