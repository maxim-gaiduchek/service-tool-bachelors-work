import React, { useCallback } from 'react';

import { PlusSquareOutlined } from '@ant-design/icons';
import { Button, ButtonProps } from 'antd';
import { UseEntitiesQueryByIds } from 'features/api';
import { IdDto } from 'features/common';

import {
    EntityTableSelectValue,
    EntityTableSelectValueType,
    UseEntityTableSelectModal,
    useResolvedEntities,
    useSelectedEntities,
} from './helpers';

export interface EntityTableSelectButtonProps<
    TEntity extends IdDto,
> extends Omit<ButtonProps, 'onClick' | 'value'> {
    value?: EntityTableSelectValue<TEntity>;
    multiple?: boolean;
    valueType?: EntityTableSelectValueType;
    isEntity: (value: unknown) => value is TEntity;
    useEntityTableSelectModal: UseEntityTableSelectModal<TEntity>;
    useEntitiesQueryByIds?: UseEntitiesQueryByIds<TEntity>;
    onEntitiesSelect?: (values: TEntity[]) => Promise<void> | void;
}

export const EntityTableSelectButton = <TEntity extends IdDto>({
    value,
    multiple = true,
    isEntity,
    useEntityTableSelectModal,
    useEntitiesQueryByIds,
    onEntitiesSelect,
    children,
    ...buttonProps
}: EntityTableSelectButtonProps<TEntity>) => {
    const { entities: resolvedEntities } = useResolvedEntities({
        value,
        multiple,
        isEntity,
        useEntitiesQueryByIds,
    });

    const { selectedEntities, replaceSelectedEntities } =
        useSelectedEntities(resolvedEntities);

    const handleSelect = useCallback(
        async (entities: TEntity[]) => {
            replaceSelectedEntities(entities);
            await onEntitiesSelect?.(entities);
        },
        [onEntitiesSelect, replaceSelectedEntities],
    );

    const { modal, show } = useEntityTableSelectModal({
        values: selectedEntities,
        multiple,
        onSelect: handleSelect,
    });

    return (
        <>
            <Button
                icon={<PlusSquareOutlined />}
                {...buttonProps}
                onClick={show}
            >
                {children}
            </Button>
            {modal}
        </>
    );
};
