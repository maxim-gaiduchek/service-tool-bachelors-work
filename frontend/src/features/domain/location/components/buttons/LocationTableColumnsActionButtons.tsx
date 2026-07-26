import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { LocationDto, useLocationUpdateModal } from 'features/domain/location';

import { GuardedButton } from 'components/buttons';

import { LocationDeleteButton } from './LocationDeleteButton';

interface LocationTableColumnsActionButtonsProps {
    location: LocationDto;
}

export const LocationTableColumnsActionButtons: React.FC<
    LocationTableColumnsActionButtonsProps
> = ({ location }) => {
    const { modal: locationUpdateModal, show: showLocationUpdateModal } =
        useLocationUpdateModal({ location });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                icon={<EditOutlined />}
                onClick={showLocationUpdateModal}
            />
            <LocationDeleteButton location={location} />
            {locationUpdateModal}
        </Space>
    );
};
