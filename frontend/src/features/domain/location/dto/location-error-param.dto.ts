import { NamedBaseEntityErrorParamDto } from 'features/errors';

export interface LocationErrorParamDto extends NamedBaseEntityErrorParamDto {
    region?: NamedBaseEntityErrorParamDto;
    company?: NamedBaseEntityErrorParamDto;
}
