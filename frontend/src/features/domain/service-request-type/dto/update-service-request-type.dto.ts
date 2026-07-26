import { TranslationMap } from 'features/lang';

export interface UpdateServiceRequestTypeDto {
    names: TranslationMap;
    descriptions?: TranslationMap;
    emergencyFlag?: boolean;
}
