import { ServiceRequestDto } from 'features/domain/service-request';

export const isServiceRequestDto = (
    value: unknown,
): value is ServiceRequestDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'requestType' in value &&
    'requestStatus' in value;
