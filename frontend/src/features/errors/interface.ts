import { type AxiosError } from 'axios';

type ErrorParamEntityType = 'VALUE';

export interface ErrorParamDto {
    index: number;
    entityType: ErrorParamEntityType | string;
}

export interface BaseEntityErrorParamDto extends ErrorParamDto {
    id: number;
    entityClass?: string;
}

export interface ObjectErrorParamDto extends ErrorParamDto {
    value: string;
    entityClass: string;
}

export interface ErrorDto {
    code: string;
    description: string;
    params?: ErrorParamDto[];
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
