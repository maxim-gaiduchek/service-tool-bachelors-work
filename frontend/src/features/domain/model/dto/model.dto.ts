import { ManufacturerDto } from 'features/domain/manufacturer';

export interface ModelDto {
    id: number;
    name: string;
    description?: string;
    deleted: boolean;
    manufacturer: ManufacturerDto;
}

export interface ModelBaseInfoDto {
    id: number;
    name: string;
    deleted: boolean;
}
