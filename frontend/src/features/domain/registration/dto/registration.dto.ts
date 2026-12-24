import { UserAuthDto } from 'features/auth';

export interface UserRegistrationInfoParams {
    token: string;
}

export interface UserRegistrationInfoDto {
    auth: Pick<UserAuthDto, 'login'>;
}

export interface UserRegistrationDto {
    token: string;
    password: string;
}
