import { LocationDto } from 'features/domain/location';

export const isLocationDto = (value: unknown): value is LocationDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'name' in value &&
    'deleted' in value;
