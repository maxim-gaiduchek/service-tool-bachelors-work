import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { USER_MANAGEMENT_ROLES } from 'features/domain/user';
import { useWorkerCreationModal } from 'features/domain/worker';

export const WorkersPageHeader: React.FC = () => {
    const { t } = useTranslation('worker', { keyPrefix: 'page.root.header' });

    const { modal: workerCreationModal, show: showWorkerCreationModal } =
        useWorkerCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
                extra={
                    <GuardedButton
                        roles={USER_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<PlusOutlined />}
                        onClick={showWorkerCreationModal}
                    >
                        {t('addButton')}
                    </GuardedButton>
                }
            />
            {workerCreationModal}
        </>
    );
};
