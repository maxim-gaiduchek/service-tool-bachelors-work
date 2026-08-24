import { ForkliftComponentDto } from 'features/domain/forklift-component';

export const isForkliftComponentDto = (
    value: unknown,
): value is ForkliftComponentDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value &&
    'type' in value &&
    value.type === 'FORKLIFT_COMPONENT';
