import { JsonPrimitive, JsonValue } from './types';

export const isJsonPrimitive = (value: unknown): value is JsonPrimitive =>
    value === null ||
    typeof value === 'string' ||
    typeof value === 'number' ||
    typeof value === 'boolean';

export const isJsonValue = (value: unknown): value is JsonValue =>
    isJsonPrimitive(value) || isJsonArray(value) || isJsonObject(value);

export const isJsonObject = (
    value: unknown,
): value is { [key: string]: JsonValue } => {
    if (typeof value !== 'object' || value === null || Array.isArray(value)) {
        return false;
    }
    return Object.values(value).every(isJsonValue);
};

export const isJsonArray = (value: unknown): value is JsonValue[] => {
    if (!Array.isArray(value)) {
        return false;
    }
    return value.every(isJsonValue);
};
