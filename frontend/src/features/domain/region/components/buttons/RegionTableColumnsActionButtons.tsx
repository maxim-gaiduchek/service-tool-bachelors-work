import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { RegionDto, useRegionUpdateModal } from 'features/domain/region';

import { GuardedButton } from 'components/buttons';

import { RegionDeleteButton } from './RegionDeleteButton';

interface RegionTableColumnsActionButtonsProps {
    region: RegionDto;
}

export const RegionTableColumnsActionButtons: React.FC<
    RegionTableColumnsActionButtonsProps
> = ({ region }) => {
    const { modal: regionUpdateModal, show: showRegionUpdateModal } =
        useRegionUpdateModal({ region });

    return (
        <Space style={{margin: 10}}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                icon={<EditOutlined />}
                onClick={showRegionUpdateModal}
            />
            <RegionDeleteButton region={region} />
            {regionUpdateModal}
        </Space>
    );
};
