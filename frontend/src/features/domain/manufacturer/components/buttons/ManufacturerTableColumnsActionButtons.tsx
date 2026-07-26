import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Button, Space } from 'antd';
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
        <Space>
            <Button
                icon={<EditOutlined />}
                onClick={showManufacturerUpdateModal}
            />
            <ManufacturerDeleteButton manufacturer={manufacturer} />
            {manufacturerUpdateModal}
        </Space>
    );
};
