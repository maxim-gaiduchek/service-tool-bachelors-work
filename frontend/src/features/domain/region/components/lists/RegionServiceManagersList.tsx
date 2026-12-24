import React from 'react';

import { SolutionOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { RegionDto } from 'features/domain/region';

import { RegionWorkersCard } from './RegionWorkersCard';

interface RegionServiceManagersListProps {
    region: RegionDto;
}

export const RegionServiceManagersList: React.FC<
    RegionServiceManagersListProps
> = ({ region }) => {
    const { t } = useTranslation('region', {
        keyPrefix: 'page.detail.worker.serviceManager',
    });

    return (
        <RegionWorkersCard
            region={region}
            workerRole="ROLE_SERVICE_MANAGER"
            title={t('title')}
            icon={<SolutionOutlined />}
        />
    );
};
