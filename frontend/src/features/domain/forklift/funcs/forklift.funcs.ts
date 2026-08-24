import { ForkliftDto } from 'features/domain/forklift';

export const isForkliftDto = (value: unknown): value is ForkliftDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value &&
    'type' in value &&
    value.type === 'FORKLIFT';
