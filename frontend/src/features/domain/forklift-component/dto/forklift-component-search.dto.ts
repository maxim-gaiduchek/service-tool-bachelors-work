import { UnitsSearchParams, UnitsSortVariant } from 'features/domain/unit';
import { BasePageDto } from 'features/search';

import { ForkliftComponentDto } from './forklift-component.dto';

export type ForkliftComponentsSortVariant = 'forklift' | UnitsSortVariant;

export interface ForkliftComponentsSearchParams extends UnitsSearchParams<ForkliftComponentsSortVariant> {
    forkliftIds?: number[];
}

export interface ForkliftComponentsPageDto extends BasePageDto {
    forkliftComponents: ForkliftComponentDto[];
}
