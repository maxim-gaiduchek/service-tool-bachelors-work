import { TranslationMap } from 'features/lang';

export type UUID = `${string}-${string}-${string}-${string}-${string}`;

export interface UuidDto {
    id: UUID;
}

export interface IdDto {
    id: number;
}

export interface BaseInfoDto {
    id: number;
    name: string;
}

export interface BaseInfoWithNamesDto {
    id: number;
    names: TranslationMap;
}

export interface DeletableBaseInfoDto {
    id: number;
    name: string;
    deleted: boolean;
}

export interface DeletableBaseInfoWithNamesDto {
    id: number;
    names: TranslationMap;
    deleted: boolean;
}
