import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useLocationCreationModal } from 'features/domain/location';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

export const LocationsPageHeader: React.FC = () => {
    const { t } = useTranslation('location', { keyPrefix: 'page.root.header' });

    const { modal: locationCreationModal, show: showLocationCreationModal } =
        useLocationCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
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
