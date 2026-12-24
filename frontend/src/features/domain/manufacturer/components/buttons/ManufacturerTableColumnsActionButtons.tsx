import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import {
    ManufacturerDto,
    useManufacturerUpdateModal,
} from 'features/domain/manufacturer';

import { ManufacturerDeleteButton } from './ManufacturerDeleteButton';

interface ManufacturerTableColumnsActionButtonsProps {
    manufacturer: ManufacturerDto;
}

export const ManufacturerTableColumnsActionButtons: React.FC<
    ManufacturerTableColumnsActionButtonsProps
> = ({ manufacturer }) => {
    const {
        modal: manufacturerUpdateModal,
        show: showManufacturerUpdateModal,
    } = useManufacturerUpdateModal({ manufacturer });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                icon={<EditOutlined />}
                onClick={showManufacturerUpdateModal}
            />
            <ManufacturerDeleteButton manufacturer={manufacturer} />
            {manufacturerUpdateModal}
        </TableActions>
    );
};
