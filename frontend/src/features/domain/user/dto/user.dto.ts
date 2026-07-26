import { AvatarLinks } from 'features/domain/avatar';
import { Role, Sex } from 'features/domain/user';

export interface UserDto {
    id: number;
    firstName: string;
    lastName: string;
    middleName?: string;
    email: string;
    phone: string;
    sex: Sex;
    roles: Role[];
    currentRole: Role; // TODO hide
    avatars?: AvatarLinks;
    authEnabled?: boolean;
}
