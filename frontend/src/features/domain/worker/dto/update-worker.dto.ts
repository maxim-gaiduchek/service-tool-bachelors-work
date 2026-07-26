import { IdDto } from 'features/common';
import { Role, Sex } from 'features/domain/user';

export interface UpdateWorkerDto {
    firstName: string;
    lastName: string;
    middleName?: string;
    email: string;
    phone: string;
    sex: Sex;
    regions: IdDto[];
    roles: Role[];
    authEnabled: boolean;
    login?: string;
    password?: string;
    sendMail: boolean;
    generatePassword: boolean;
}
