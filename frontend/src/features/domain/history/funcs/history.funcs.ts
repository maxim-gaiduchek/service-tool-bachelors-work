import { isJsonObject } from 'features/json';

export interface HistoryNamedEntity {
    id: number;
    name: string;
    deleted?: boolean;
}

export const isHistoryNamedEntity = (
    value: unknown,
): value is HistoryNamedEntity =>
    isJsonObject(value) &&
    typeof value.id === 'number' &&
    typeof value.name === 'string';

export const toHistoryNamedEntities = (value: unknown): HistoryNamedEntity[] =>
    Array.isArray(value) ? value.filter(isHistoryNamedEntity) : [];

export const toHistoryStrings = (value: unknown): string[] =>
    Array.isArray(value)
        ? value.filter((item): item is string => typeof item === 'string')
        : [];
