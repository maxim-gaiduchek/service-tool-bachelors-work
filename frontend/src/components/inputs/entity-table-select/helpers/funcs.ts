import { IdDto, isIdDto } from 'features/common';

import { EntityTableSelectValue, EntityTableSelectValueType } from './types';

export const extractEntityId = (value: unknown): number | undefined => {
    if (typeof value === 'number') {
        return value;
    }
    if (isIdDto(value)) {
        return value.id;
    }
    return undefined;
};

export const extractIdsFromValue = <TEntity extends IdDto>(
    value: EntityTableSelectValue<TEntity>,
    multiple: boolean,
): number[] => {
    if (value === undefined) {
        return [];
    }

    if (multiple) {
        if (!Array.isArray(value)) {
            return [];
        }

        return value
            .map(extractEntityId)
            .filter((item): item is number => typeof item === 'number');
    }

    const id = extractEntityId(value);
    return typeof id === 'number' ? [id] : [];
};

export const extractEntitiesFromValue = <TEntity extends IdDto>(
    value: EntityTableSelectValue<TEntity>,
    multiple: boolean,
    isEntity: (val: unknown) => val is TEntity,
): TEntity[] => {
    if (value === undefined) {
        return [];
    }

    if (multiple) {
        if (!Array.isArray(value)) {
            return [];
        }
        return value.filter(isEntity);
    }

    return isEntity(value) ? [value] : [];
};

export const mapEntitiesToOutgoingValue = <TEntity extends IdDto>(
    entities: TEntity[],
    valueType: EntityTableSelectValueType,
    multiple: boolean,
): number | number[] | IdDto | IdDto[] | TEntity | TEntity[] | undefined => {
    if (multiple) {
        if (valueType === 'entity') {
            return entities;
        }
        if (valueType === 'idDto') {
            return entities.map((entity) => ({ id: entity.id }));
        }
        return entities.map((entity) => entity.id);
    }

    const entity = entities[0];
    if (!entity) {
        return undefined;
    }

    if (valueType === 'entity') {
        return entity;
    }
    if (valueType === 'idDto') {
        return { id: entity.id };
    }
    return entity.id;
};

export const areEntitiesEqual = <TEntity extends IdDto>(
    left: TEntity[],
    right: TEntity[],
): boolean => {
    if (left === right) {
        return true;
    }
    if (left.length !== right.length) {
        return false;
    }
    return left.every((entity, index) => entity.id === right[index]?.id);
};
