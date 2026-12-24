import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useRegionCreationModal } from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

export const RegionsPageHeader: React.FC = () => {
    const { t } = useTranslation('region', { keyPrefix: 'page.root.header' });

    const { modal: regionCreationModal, show: showRegionCreationModal } =
        useRegionCreationModal();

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
                            onClick={showRegionCreationModal}
                        >
                            {t('addButton')}
                        </GuardedButton>
                }
            />
            {regionCreationModal}
        </>
    );
};
