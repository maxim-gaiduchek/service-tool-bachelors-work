import { BaseEntityErrorParamDto } from 'features/errors';

import { Role } from 'features/domain/user';

export interface UserErrorParamDto extends BaseEntityErrorParamDto {
    firstName?: string;
    lastName?: string;
    middleName?: string;
    roles?: Role[];
    deleted?: boolean;
}
