import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    LocationDeleteButton,
    LocationDto,
    useLocationUpdateModal,
} from 'features/domain/location';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface LocationPageHeaderProps {
    location: LocationDto;
}

export const LocationPageHeader: React.FC<LocationPageHeaderProps> = ({
    location,
}) => {
    const { t } = useTranslation();
    const ns = 'location.page.detail.header';

    const { modal: locationUpdateModal, show: showLocationUpdateModal } =
        useLocationUpdateModal({ location });

    return (
        <>
            <PageHeader
                title={location.name}
                path
                pathTitle={location.name}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            icon={<EditOutlined />}
                            onClick={showLocationUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        <LocationDeleteButton location={location}>
                            {t(`${ns}.deleteButton`)}
                        </LocationDeleteButton>
                    </Space>
                }
            />
            {locationUpdateModal}
        </>
    );
};
