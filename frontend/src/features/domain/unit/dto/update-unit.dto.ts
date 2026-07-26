import { IdDto } from 'features/common';

export interface UpdateUnitDto {
    serialNumber: string;
    model: string;
    yearOfProduction: number;
    description?: string;
    manufacturer: IdDto;
    equipmentType: IdDto;
    location: IdDto;
    contract?: IdDto;
}
