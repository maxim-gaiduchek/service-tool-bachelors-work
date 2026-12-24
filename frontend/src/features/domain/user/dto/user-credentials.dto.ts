import { UserRegistrationType } from 'features/domain/user';

export interface UserCredentialsDto {
    registrationType: UserRegistrationType;
    login: string;
    email: string;
    password?: string;
    generatePassword?: boolean;
    sendMail?: boolean;
    authEnabled?: boolean;
}
