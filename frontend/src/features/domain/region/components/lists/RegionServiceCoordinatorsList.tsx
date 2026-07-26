import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { Empty } from 'antd';
import { RegionDto } from 'features/domain/region';
import { UserBadge } from 'features/domain/user';
import { useWorkersQuery } from 'features/domain/worker';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import { LoadingLayout } from 'components/layout';
import { TitleWithIcon } from 'components/text';

interface RegionServiceCoordinatorsListProps {
    region: RegionDto;
}

export const RegionServiceCoordinatorsList: React.FC<
    RegionServiceCoordinatorsListProps
> = ({ region }) => {
    const {
        data: serviceCoordinatorsPage,
        isLoading: serviceCoordinatorsLoading,
    } = useWorkersQuery({
        regionIds: [region.id],
        roles: ['ROLE_SERVICE_COORDINATOR'],
        pageSize: 0,
    });

    const { t } = useTranslation();
    const ns = 'region.page.detail.worker.serviceCoordinator';

    if (serviceCoordinatorsLoading) {
        return <LoadingLayout />;
    }
    return (
        <StretchedFlex byWidth vertical>
            <TitleWithIcon icon={<ToolOutlined />} level={3}>
                {t(`${ns}.title`)}
            </TitleWithIcon>
            {serviceCoordinatorsPage &&
            serviceCoordinatorsPage.workers.length > 0 ? (
                <StretchedFlex byWidth gap="large" wrap>
                    {serviceCoordinatorsPage?.workers.map((worker) => (
                        <UserBadge user={worker} />
                    ))}
                </StretchedFlex>
            ) : (
                <Empty styles={{ image: { height: 50 } }} />
            )}
        </StretchedFlex>
    );
};
