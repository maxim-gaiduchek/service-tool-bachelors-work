import React, { useCallback, useMemo } from 'react';

import { PlusSquareOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';

import { UseEntitiesQueryByIds } from 'features/api';
import { IdDto } from 'features/common';

import {
    EntityTableSelectMultipleValue,
    EntityTableSelectSingleValue,
    EntityTableSelectValueType,
    mapEntitiesToOutgoingValue,
    UseEntityTableSelectModal,
    useResolvedEntities,
    useSelectedEntities,
} from './helpers';

interface BaseEntityTableSelectProps<TEntity extends IdDto> extends Omit<
    SelectProps<number | number[]>,
    'value' | 'onChange' | 'mode' | 'options'
> {
    valueType?: EntityTableSelectValueType;
    isEntity: (value: unknown) => value is TEntity;
    getEntityLabel: (entity: TEntity) => React.ReactNode;
    useEntityTableSelectModal: UseEntityTableSelectModal<TEntity>;
    useEntitiesQueryByIds?: UseEntitiesQueryByIds<TEntity>;
    searchParams?: object;
    prefix?: React.ReactNode;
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

export const EntityTableSelect = <TEntity extends IdDto>({
    value,
    onChange,
    multiple = true,
    valueType = 'number',
    isEntity,
    getEntityLabel,
    useEntityTableSelectModal,
    useEntitiesQueryByIds,
    searchParams,
    disabled,
    allowClear = true,
    prefix,
    ...selectProps
}: EntityTableSelectProps<TEntity>) => {
    const { entities: resolvedEntities, loading: queryLoading } =
        useResolvedEntities({
            value,
            multiple,
            isEntity,
            useEntitiesQueryByIds,
        });

    const { selectedEntities, setSelectedEntities, replaceSelectedEntities } =
        useSelectedEntities(resolvedEntities);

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
        replaceSelectedEntities(emptyEntities);
        emitChange(emptyEntities);
    }, [emitChange, replaceSelectedEntities]);

    const handleModalSelect = useCallback(
        async (entities: TEntity[]) => {
            replaceSelectedEntities(entities);
            emitChange(entities);
        },
        [emitChange, replaceSelectedEntities],
    );

    const { modal, show: showModal } = useEntityTableSelectModal({
        values: selectedEntities,
        multiple,
        onSelect: handleModalSelect,
        searchParams,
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
        [emitChange, setSelectedEntities],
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
        suffix: <PlusSquareOutlined />,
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
