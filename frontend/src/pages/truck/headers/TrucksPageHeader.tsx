import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useTruckCreationModal } from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

export const TrucksPageHeader: React.FC = () => {
    const { t } = useTranslation('truck', { keyPrefix: 'page.root.header' });

    const { modal: truckCreationModal, show: showTruckCreationModal } =
        useTruckCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
                extra={
                    <GuardedButton
                            roles={UNIT_MANAGEMENT_ROLES}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showTruckCreationModal}
                        >
                            {t('addButton')}
                        </GuardedButton>
                }
            />
            {truckCreationModal}
        </>
    );
};
