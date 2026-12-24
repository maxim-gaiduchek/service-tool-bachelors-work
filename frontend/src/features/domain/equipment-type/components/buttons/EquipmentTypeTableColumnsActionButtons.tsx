import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import {
    EquipmentTypeDeleteButton,
    EquipmentTypeDto,
    useEquipmentTypeUpdateModal,
} from 'features/domain/equipment-type';

interface EquipmentTypeTableColumnsActionButtonsProps {
    equipmentType: EquipmentTypeDto;
}

export const EquipmentTypeTableColumnsActionButtons: React.FC<
    EquipmentTypeTableColumnsActionButtonsProps
> = ({ equipmentType }) => {
    const {
        modal: equipmentTypeUpdateModal,
        show: showEquipmentTypeUpdateModal,
    } = useEquipmentTypeUpdateModal({ equipmentType });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                icon={<EditOutlined />}
                onClick={showEquipmentTypeUpdateModal}
            />
            <EquipmentTypeDeleteButton equipmentType={equipmentType} />
            {equipmentTypeUpdateModal}
        </TableActions>
    );
};
