import { RegionDto } from 'features/domain/region';
import { Role, UserDto } from 'features/domain/user';

export interface WorkerDto extends UserDto {
    regions: RegionDto[];
    roles: Role[];
}
