import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useWorkerCreationModal } from 'features/domain/worker';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const WorkersPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'worker.page.root.header';

    const { modal: workerCreationModal, show: showWorkerCreationModal } =
        useWorkerCreationModal();

    return (
        <>
            <PageHeader
                title={t(`${ns}.title`)}
                path
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN']}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showWorkerCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {workerCreationModal}
        </>
    );
};
