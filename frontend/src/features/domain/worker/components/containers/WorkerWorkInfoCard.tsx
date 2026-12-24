import React from 'react';

import {
    GlobalOutlined,
    TeamOutlined,
    UserSwitchOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { RegionLink } from 'features/domain/region';
import { RoleBadge, rolesComparator } from 'features/domain/user';
import { WorkerDto } from 'features/domain/worker';

interface WorkerCompanyInfoCardProps {
    worker: WorkerDto;
}

export const WorkerWorkInfoCard: React.FC<WorkerCompanyInfoCardProps> = ({
    worker,
}) => {
    const { t } = useTranslation('worker', { keyPrefix: 'page.detail.work' });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <GlobalOutlined />,
            title: `${t('regions')}:`,
            value: (worker.regions ?? []).map((region) => (
                <RegionLink key={region.id} region={region} />
            )),
        },
        {
            icon: <UserSwitchOutlined />,
            title: `${t('roles')}:`,
            value: worker.roles
                .toSorted(rolesComparator)
                .map((role) => <RoleBadge key={role} role={role} />),
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<TeamOutlined />}
            listItems={items}
        />
    );
};
