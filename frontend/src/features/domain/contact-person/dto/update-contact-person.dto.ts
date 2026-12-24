import { IdDto } from 'features/common';

import { CustomFieldDto } from 'features/domain/custom-field';
import { Sex, UserBaseInfoDto } from 'features/domain/user';

export interface UpdateContactPersonDto extends UserBaseInfoDto {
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
    generatePassword?: boolean;
    customFields?: CustomFieldDto[];
}
