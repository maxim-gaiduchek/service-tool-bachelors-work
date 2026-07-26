import { TranslationMap } from 'features/lang';

export interface CreateServiceRequestTypeDto {
    names: TranslationMap;
    descriptions?: TranslationMap;
    emergencyFlag?: boolean;
}
