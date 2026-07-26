import React, { useCallback, useEffect, useMemo, useState } from 'react';

import { PlusSquareOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { IdDto, isIdDto } from 'features/common';

import { UseModalHook } from 'components/modal';

export type EntityTableSelectSingleValue<TEntity extends IdDto> =
    | number
    | IdDto
    | TEntity
    | undefined;

export type EntityTableSelectMultipleValue<TEntity extends IdDto> =
    | number[]
    | IdDto[]
    | TEntity[]
    | undefined;

type EntityTableSelectValue<TEntity extends IdDto> =
    | EntityTableSelectSingleValue<TEntity>
    | EntityTableSelectMultipleValue<TEntity>;

export type EntityTableSelectValueType = 'number' | 'idDto' | 'entity';

export interface UseEntityTableSelectModalProps<TEntity extends IdDto> {
    values?: TEntity[];
    onSelect: (values: TEntity[]) => Promise<void>;
    multiple?: boolean;
}

export type UseEntityTableSelectModalResult = UseModalHook;

export type UseEntityTableSelectModal<TEntity extends IdDto> = (
    props: UseEntityTableSelectModalProps<TEntity>,
) => UseEntityTableSelectModalResult;

export interface UseEntitiesQueryByIdsResult<TEntity extends IdDto> {
    data?: TEntity[];
    isLoading: boolean;
}

export type UseEntitiesQueryByIds<TEntity extends IdDto> = (
    ids: number[],
    enabled: boolean,
) => UseEntitiesQueryByIdsResult<TEntity>;

interface BaseEntityTableSelectProps<TEntity extends IdDto> extends Omit<
    SelectProps<number | number[]>,
    'value' | 'onChange' | 'mode' | 'options'
> {
    valueType?: EntityTableSelectValueType;
    isEntity: (value: unknown) => value is TEntity;
    getEntityLabel: (entity: TEntity) => React.ReactNode;
    useEntityTableSelectModal: UseEntityTableSelectModal<TEntity>;
    useEntitiesQueryByIds?: UseEntitiesQueryByIds<TEntity>;
    prefix?: React.ReactNode;
    suffixIcon?: React.ReactNode;
}

export interface EntityTableSelectSingleProps<
    TEntity extends IdDto,
> extends BaseEntityTableSelectProps<TEntity> {
    multiple?: false;
    value?: EntityTableSelectSingleValue<TEntity>;
    onChange?: (value: number | IdDto | TEntity | undefined) => void;
}

export interface EntityTableSelectMultipleProps<
    TEntity extends IdDto,
> extends BaseEntityTableSelectProps<TEntity> {
    multiple: true;
    value?: EntityTableSelectMultipleValue<TEntity>;
    onChange?: (value: number[] | IdDto[] | TEntity[] | undefined) => void;
}

export type EntityTableSelectProps<TEntity extends IdDto> =
    | EntityTableSelectSingleProps<TEntity>
    | EntityTableSelectMultipleProps<TEntity>;

const EMPTY_ENTITIES: never[] = [];

const extractEntityId = (value: unknown): number | undefined => {
    if (typeof value === 'number') {
        return value;
    }
    if (isIdDto(value)) {
        return value.id;
    }
    return undefined;
};

const extractIdsFromValue = <TEntity extends IdDto>(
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

const extractEntitiesFromValue = <TEntity extends IdDto>(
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

const mapEntitiesToOutgoingValue = <TEntity extends IdDto>(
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

const areEntitiesEqual = <TEntity extends IdDto>(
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

export const EntityTableSelect = <TEntity extends IdDto>({
    value,
    onChange,
    multiple = true,
    valueType = 'number',
    isEntity,
    getEntityLabel,
    useEntityTableSelectModal,
    useEntitiesQueryByIds,
    disabled,
    allowClear = true,
    prefix,
    ...selectProps
}: EntityTableSelectProps<TEntity>) => {
    const directEntities = useMemo(
        () => extractEntitiesFromValue(value, multiple, isEntity),
        [value, multiple, isEntity],
    );

    const idsFromValue = useMemo(
        () => extractIdsFromValue(value, multiple),
        [value, multiple],
    );

    const shouldHydrateByIds =
        directEntities.length === 0 && idsFromValue.length > 0;

    const queryResult = useEntitiesQueryByIds?.(
        idsFromValue,
        shouldHydrateByIds,
    );

    const hydratedEntities = useMemo(
        () => queryResult?.data ?? (EMPTY_ENTITIES as TEntity[]),
        [queryResult?.data],
    );

    const queryLoading = queryResult?.isLoading ?? false;

    const resolvedEntities = useMemo(() => {
        if (directEntities.length > 0) {
            return directEntities;
        }
        if (shouldHydrateByIds) {
            return hydratedEntities;
        }
        return EMPTY_ENTITIES as TEntity[];
    }, [directEntities, hydratedEntities, shouldHydrateByIds]);

    const [selectedEntities, setSelectedEntities] =
        useState<TEntity[]>(resolvedEntities);

    useEffect(() => {
        setSelectedEntities((prev) =>
            areEntitiesEqual(prev, resolvedEntities) ? prev : resolvedEntities,
        );
    }, [resolvedEntities]);

    const emitChange = useCallback(
        (entities: TEntity[]) => {
            const mappedValue = mapEntitiesToOutgoingValue(
                entities,
                valueType,
                multiple,
            );

            if (multiple) {
                (
                    onChange as EntityTableSelectMultipleProps<TEntity>['onChange']
                )?.(mappedValue as number[] | IdDto[] | TEntity[] | undefined);
                return;
            }

            (onChange as EntityTableSelectSingleProps<TEntity>['onChange'])?.(
                mappedValue as number | IdDto | TEntity | undefined,
            );
        },
        [multiple, onChange, valueType],
    );

    const handleClear = useCallback(() => {
        const emptyEntities: TEntity[] = [];
        setSelectedEntities(emptyEntities);
        emitChange(emptyEntities);
    }, [emitChange]);

    const handleModalSelect = useCallback(
        async (entities: TEntity[]) => {
            setSelectedEntities((prev) =>
                areEntitiesEqual(prev, entities) ? prev : entities,
            );
            emitChange(entities);
        },
        [emitChange],
    );

    const { modal, show: showModal } = useEntityTableSelectModal({
        values: selectedEntities,
        multiple,
        onSelect: handleModalSelect,
    });

    const options = useMemo(
        () =>
            selectedEntities.map((entity) => ({
                value: entity.id,
                label: getEntityLabel(entity),
            })),
        [selectedEntities, getEntityLabel],
    );

    const selectValue = useMemo(() => {
        if (multiple) {
            return selectedEntities.map((entity) => entity.id);
        }
        return selectedEntities[0]?.id;
    }, [selectedEntities, multiple]);

    const handleDeselect = useCallback(
        (id: number) => {
            setSelectedEntities((prev) => {
                const next = prev.filter((entity) => entity.id !== id);
                emitChange(next);
                return next;
            });
        },
        [emitChange],
    );

    const handleMouseDown: React.MouseEventHandler<HTMLDivElement> = (e) => {
        if (disabled) {
            return;
        }

        const target = e.target as HTMLElement;
        if (
            target.closest('.ant-select-clear') ||
            target.closest('.ant-select-selection-item-remove')
        ) {
            return;
        }

        e.preventDefault();
        showModal();
    };

    const commonSelectProps = {
        ...selectProps,
        options,
        prefix,
        open: false,
        loading: queryLoading,
        disabled,
        notFoundContent: null,
        showSearch: false,
        allowClear,
        onClear: handleClear,
        onMouseDown: handleMouseDown,
        suffixIcon: <PlusSquareOutlined />,
    };

    if (multiple) {
        return (
            <>
                <Select<number[]>
                    {...(commonSelectProps as SelectProps<number[]>)}
                    mode="multiple"
                    value={selectValue as number[]}
                    onDeselect={handleDeselect}
                />
                {modal}
            </>
        );
    }

    return (
        <>
            <Select<number>
                {...(commonSelectProps as SelectProps<number>)}
                value={selectValue as number | undefined}
                onDeselect={handleDeselect}
            />
            {modal}
        </>
    );
};
