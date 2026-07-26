import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { buildUserName } from 'features/domain/user';
import { useWorkerUpdateModal, WorkerDto } from 'features/domain/worker';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface WorkerPageHeaderProps {
    worker: WorkerDto;
}

export const WorkerPageHeader: React.FC<WorkerPageHeaderProps> = ({
    worker,
}) => {
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'worker.page.detail.header';

    const { modal: workerUpdateModal, show: showWorkerUpdateModal } =
        useWorkerUpdateModal({ worker });

    return (
        <>
            <PageHeader
                title={buildUserName(worker, lang)}
                path
                pathTitle={buildUserName(worker, lang)}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN']}
                            icon={<EditOutlined />}
                            onClick={showWorkerUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {workerUpdateModal}
        </>
    );
};
