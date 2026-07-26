import React from 'react';

import {
    GlobalOutlined,
    TeamOutlined,
    UserSwitchOutlined,
} from '@ant-design/icons';
import { RegionsLinksCol } from 'features/domain/region';
import { RolesCol } from 'features/domain/user';
import { WorkerDto } from 'features/domain/worker';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface WorkerCompanyInfoCardProps {
    worker: WorkerDto;
}

export const WorkerWorkInfoCard: React.FC<WorkerCompanyInfoCardProps> = ({
    worker,
}) => {
    const { t } = useTranslation();
    const ns = 'worker.page.detail.work';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <GlobalOutlined />,
            title: `${t(`${ns}.regions`)}:`,
            value:
                worker.regions && worker.regions.length > 0 ? (
                    <RegionsLinksCol regions={worker.regions} />
                ) : (
                    '-'
                ),
        },
        {
            icon: <UserSwitchOutlined />,
            title: `${t(`${ns}.roles`)}:`,
            value: <RolesCol roles={worker.roles} />,
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<TeamOutlined />}
            listItems={items}
        />
    );
};
