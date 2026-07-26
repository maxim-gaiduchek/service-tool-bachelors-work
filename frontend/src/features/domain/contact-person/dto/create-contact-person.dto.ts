import { IdDto } from 'features/common';
import { Sex } from 'features/domain/user';

export interface CreateContactPersonDto {
    firstName: string;
    lastName: string;
    middleName?: string;
    email: string;
    phone: string;
    sex: Sex;
    company: IdDto;
    locations?: IdDto[];
    authEnabled: boolean;
    login?: string;
    password?: string;
    sendMail: boolean;
    generatePassword: boolean;
}
