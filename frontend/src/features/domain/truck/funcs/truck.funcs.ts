import { TruckDto } from 'features/domain/truck';

export const isTruckDto = (value: unknown): value is TruckDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value &&
    'type' in value &&
    value.type === 'TRUCK';
