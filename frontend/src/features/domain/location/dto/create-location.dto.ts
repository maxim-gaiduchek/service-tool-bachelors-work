import { IdDto } from 'features/common';

export interface CreateLocationDto {
    name: string;
    description?: string;
    address?: string;
    region: IdDto;
    company: IdDto;
}
