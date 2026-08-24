import {
    BaseInfoDto,
    BaseInfoWithNamesDto,
    DeletableBaseInfoDto,
    DeletableBaseInfoWithNamesDto,
    IdDto,
} from 'features/common';
import { isTranslationMap } from 'features/lang';

export const isObject = (value: unknown): value is Record<string, unknown> =>
    typeof value === 'object' && value !== null;

export const isNumber = (value: unknown): value is number =>
    typeof value === 'number';

export const isString = (value: unknown): value is string =>
    typeof value === 'string';

export const isBoolean = (value: unknown): value is boolean =>
    typeof value === 'boolean';

export const isIdDto = (value: unknown): value is IdDto =>
    isObject(value) && isNumber(value.id);

export const isBaseInfoDto = (value: unknown): value is BaseInfoDto =>
    isObject(value) && isNumber(value.id) && isString(value.name);

export const isBaseInfoWithNamesDto = (
    value: unknown,
): value is BaseInfoWithNamesDto =>
    isObject(value) && isNumber(value.id) && isTranslationMap(value.names);

export const isDeletableBaseInfoDto = (
    value: unknown,
): value is DeletableBaseInfoDto =>
    isObject(value) &&
    isNumber(value.id) &&
    isString(value.name) &&
    isBoolean(value.deleted);

export const isDeletableBaseInfoWithNamesDto = (
    value: unknown,
): value is DeletableBaseInfoWithNamesDto =>
    isObject(value) &&
    isNumber(value.id) &&
    isTranslationMap(value.names) &&
    isBoolean(value.deleted);

export const isArrayOf = <T>(
    value: unknown,
    guard: (item: unknown) => item is T,
): value is T[] => Array.isArray(value) && value.every(guard);
