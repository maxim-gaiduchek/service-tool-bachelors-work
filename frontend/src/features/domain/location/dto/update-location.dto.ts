import { IdDto } from 'features/common';

export interface UpdateLocationDto {
    name: string;
    description?: string;
    address?: string;
    region: IdDto;
    company: IdDto;
}
