import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { RegionDto } from 'features/domain/region';

import { RegionWorkersCard } from './RegionWorkersCard';

interface RegionServiceCoordinatorsListProps {
    region: RegionDto;
}

export const RegionServiceCoordinatorsList: React.FC<
    RegionServiceCoordinatorsListProps
> = ({ region }) => {
    const { t } = useTranslation('region', {
        keyPrefix: 'page.detail.worker.serviceCoordinator',
    });

    return (
        <RegionWorkersCard
            region={region}
            workerRole="ROLE_SERVICE_COORDINATOR"
            title={t('title')}
            icon={<ToolOutlined />}
        />
    );
};
