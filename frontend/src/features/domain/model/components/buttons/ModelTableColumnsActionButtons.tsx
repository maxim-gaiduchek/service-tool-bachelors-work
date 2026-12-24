import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { ModelDto, useModelUpdateModal } from 'features/domain/model';

import { ModelDeleteButton } from './ModelDeleteButton';

interface ModelTableColumnsActionButtonsProps {
    model: ModelDto;
}

export const ModelTableColumnsActionButtons: React.FC<
    ModelTableColumnsActionButtonsProps
> = ({ model }) => {
    const { modal, show } = useModelUpdateModal({ model });

    return (
        <TableActions>
            <GuardedButton hint="edit" icon={<EditOutlined />} onClick={show} />
            <ModelDeleteButton model={model} />
            {modal}
        </TableActions>
    );
};
