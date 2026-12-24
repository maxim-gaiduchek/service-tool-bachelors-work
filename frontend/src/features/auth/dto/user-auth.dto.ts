import { UserDto } from 'features/domain/user';

export interface UserAuthDto {
    login: string;
    user: UserDto;
}
