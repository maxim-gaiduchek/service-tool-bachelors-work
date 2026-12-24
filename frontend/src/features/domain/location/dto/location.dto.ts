import { CompanyDto } from 'features/domain/company';
import { RegionDto } from 'features/domain/region';

export interface LocationDto {
    id: number;
    name: string;
    description?: string;
    address?: string;
    deleted: boolean;
    region: RegionDto;
    company: CompanyDto | null;
}
