import { IdDto } from 'features/common';

import { CustomFieldDto } from 'features/domain/custom-field';
import {
    Role,
    Sex,
    UserBaseInfoDto,
    UserCredentialsDto,
} from 'features/domain/user';

export interface UpdateWorkerDto extends UserBaseInfoDto {
    firstName: string;
    lastName: string;
    middleName?: string;
    email: string;
    phone: string;
    sex: Sex;
    regions: IdDto[];
    roles: Role[];
    credentials?: UserCredentialsDto;
    customFields?: CustomFieldDto[];
}
