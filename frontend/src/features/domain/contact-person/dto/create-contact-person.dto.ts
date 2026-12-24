import { IdDto } from 'features/common';

import { CustomFieldDto } from 'features/domain/custom-field';
import { Sex, UserBaseInfoDto, UserCredentialsDto } from 'features/domain/user';

export interface CreateContactPersonDto extends UserBaseInfoDto {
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
    credentials?: UserCredentialsDto;
    customFields?: CustomFieldDto[];
}
