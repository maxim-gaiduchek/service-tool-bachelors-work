import React from 'react';

import { EnvironmentOutlined, PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { useLocationCreationModal } from 'features/domain/location';
import { RegionDto } from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface RegionLocationsTableHeaderProps {
    region: RegionDto;
}

export const RegionLocationsTableHeader: React.FC<
    RegionLocationsTableHeaderProps
> = ({ region }) => {
    const { t } = useTranslation('region', {
        keyPrefix: 'page.detail.location.table.header',
    });

    const {
        modal: locationCreationModal,
        show: showLocationCreationModal,
    } = useLocationCreationModal({ defaultRegion: region });

    return (
        <>
            <SectionHeader
                title={t('title')}
                icon={<EnvironmentOutlined />}
                extra={
                    <GuardedButton
                        roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<PlusOutlined />}
                        onClick={showLocationCreationModal}
                    >
                        {t('addButton')}
                    </GuardedButton>
                }
            />
            {locationCreationModal}
        </>
    );
};
