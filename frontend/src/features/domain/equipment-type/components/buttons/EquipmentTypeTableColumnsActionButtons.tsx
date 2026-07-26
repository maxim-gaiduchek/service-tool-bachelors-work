import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Button, Space } from 'antd';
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
        <Space>
            <Button
                icon={<EditOutlined />}
                onClick={showEquipmentTypeUpdateModal}
            />
            <EquipmentTypeDeleteButton equipmentType={equipmentType} />
            {equipmentTypeUpdateModal}
        </Space>
    );
};
