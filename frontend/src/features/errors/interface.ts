import { type AxiosError } from 'axios';

import { type TranslationMap } from 'features/lang';

export type ErrorParamEntityType = 'ENTITY' | 'VALUE';

export interface ErrorParamDto {
    index: number;
    entityType?: ErrorParamEntityType;
    entityClass?: string;
}

export interface BaseEntityErrorParamDto extends ErrorParamDto {
    id: number;
}

export interface NamedBaseEntityErrorParamDto extends BaseEntityErrorParamDto {
    name?: string;
    deleted?: boolean;
}

export interface BaseEntityWithNamesErrorParamDto extends BaseEntityErrorParamDto {
    names?: TranslationMap;
    deleted?: boolean;
}

export interface ObjectErrorParamDto extends ErrorParamDto {
    value?: string;
}

export interface ErrorDto {
    statusCode?: string;
    code: string;
    description: string;
    developerDescription?: string;
    params?: ErrorParamDto[];
    errors?: Record<string, string[]>;
}

export type CustomAxiosError = AxiosError<ErrorDto>;

// types check

export const isErrorDto = (data: any): data is ErrorDto =>
    typeof data === 'object' &&
    !!data &&
    typeof data.code === 'string' &&
    typeof data.description === 'string' &&
    (data.params === undefined || Array.isArray(data.params));

export const isBaseEntityErrorParam = (
    param: ErrorParamDto,
): param is BaseEntityErrorParamDto =>
    !!param && typeof (param as BaseEntityErrorParamDto).id !== 'undefined';

export const isObjectErrorParam = (
    param: ErrorParamDto,
): param is ObjectErrorParamDto =>
    !!param && typeof (param as ObjectErrorParamDto).value !== 'undefined';
