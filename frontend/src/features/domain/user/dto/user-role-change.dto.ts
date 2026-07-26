import { Role } from 'features/domain/user';

export interface UserRoleChangeDto {
    userId: number;
    role: Role;
}
