import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    LocationDeleteButton,
    LocationDto,
    useLocationUpdateModal,
} from 'features/domain/location';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface LocationPageHeaderProps {
    location: LocationDto;
}

export const LocationPageHeader: React.FC<LocationPageHeaderProps> = ({
    location,
}) => {
    const { t } = useTranslation('location', {
        keyPrefix: 'page.detail.header',
    });

    const { modal: locationUpdateModal, show: showLocationUpdateModal } =
        useLocationUpdateModal({ location });

    return (
        <>
            <PageHeader
                title={location.name}
                path
                pathTitle={location.name}
                extra={
                    <>
                        <GuardedButton
                            roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showLocationUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <LocationDeleteButton location={location}>
                            {t('deleteButton')}
                        </LocationDeleteButton>
                    </>
                }
            />
            {locationUpdateModal}
        </>
    );
};
