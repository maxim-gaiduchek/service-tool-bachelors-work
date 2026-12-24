import { AvatarLinks } from 'features/domain/avatar';
import { Role, Sex } from 'features/domain/user';

export interface UserBaseInfoDto {
    id?: number;
    firstName: string;
    lastName: string;
    middleName?: string;
    email: string;
    phone: string;
}

export interface UserDto extends UserBaseInfoDto {
    id: number;
    sex: Sex;
    roles: Role[];
    currentRole: Role; // TODO hide
    avatars?: AvatarLinks;
    authEnabled?: boolean;
    deleted?: boolean;
}
