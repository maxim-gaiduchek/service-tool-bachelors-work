import { CompanyDto } from 'features/domain/company';
import { LocationDto } from 'features/domain/location';
import { UserDto } from 'features/domain/user';

export interface ContactPersonDto extends UserDto {
    company: CompanyDto;
    locations?: LocationDto[];
}
