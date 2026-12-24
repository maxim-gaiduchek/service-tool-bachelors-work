export type CustomFieldEntityType =
    | 'COMPANY'
    | 'CONTRACT'
    | 'REGION'
    | 'LOCATION'
    | 'USER'
    | 'UNIT'
    | 'SERVICE_REQUEST';

export const CUSTOM_FIELD_KEY_MAX_LENGTH = 255;
export const CUSTOM_FIELD_VALUE_MAX_LENGTH = 1023;
export const MAX_CUSTOM_FIELDS = 100;
