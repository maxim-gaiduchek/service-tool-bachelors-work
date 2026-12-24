import React, { useState } from 'react';

import { Table, TableProps } from 'antd';

import { IdDto } from 'features/common';

import { areEntitiesEqual } from './funcs';

interface UseEntityTableSelectionProps<TEntity extends IdDto> {
    values: TEntity[];
    multiple: boolean;
    isDisabled?: (entity: TEntity) => boolean;
}

export const useEntityTableSelection = <TEntity extends IdDto>({
    values,
    multiple,
    isDisabled,
}: UseEntityTableSelectionProps<TEntity>) => {
    const [selectedEntities, setSelectedEntities] = useState<TEntity[]>(values);
    const [syncedValues, setSyncedValues] = useState<TEntity[]>(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedEntities(values);
    }

    const handleChange = (
        selectedRowKeys: React.Key[],
        selectedRows: (TEntity | undefined)[],
    ) =>
        setSelectedEntities((prev) => {
            const keys = new Set(selectedRowKeys.map(Number));
            const kept = prev.filter(({ id }) => keys.has(id));
            const keptIds = new Set(kept.map(({ id }) => id));
            const added = selectedRows.filter(
                (row): row is TEntity => !!row && !keptIds.has(row.id),
            );
            if (multiple) {
                return [...kept, ...added];
            }
            return (added.length > 0 ? added : kept).slice(-1);
        });

    const removeEntity = (id: number) =>
        setSelectedEntities((prev) =>
            prev.filter((entity) => entity.id !== id),
        );

    const getRowSelection = <
        TRow extends TEntity = TEntity,
    >(): TableProps<TRow>['rowSelection'] => ({
        type: multiple ? 'checkbox' : 'radio',
        selectedRowKeys: selectedEntities.map(({ id }) => id),
        onChange: handleChange,
        selections: multiple
            ? [Table.SELECTION_ALL, Table.SELECTION_NONE]
            : undefined,
        preserveSelectedRowKeys: true,
        getCheckboxProps: (entity: TRow) => ({
            disabled: isDisabled?.(entity) ?? false,
        }),
    });

    return {
        selectedEntities,
        setSelectedEntities,
        removeEntity,
        rowSelection: getRowSelection(),
        getRowSelection,
    };
};
