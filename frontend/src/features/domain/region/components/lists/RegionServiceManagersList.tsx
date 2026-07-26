import React from 'react';

import { SolutionOutlined } from '@ant-design/icons';
import { Empty } from 'antd';
import { RegionDto } from 'features/domain/region';
import { UserBadge } from 'features/domain/user';
import { useWorkersQuery } from 'features/domain/worker';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import { LoadingLayout } from 'components/layout';
import { TitleWithIcon } from 'components/text';

interface RegionServiceManagersListProps {
    region: RegionDto;
}

export const RegionServiceManagersList: React.FC<
    RegionServiceManagersListProps
> = ({ region }) => {
    const { data: serviceManagersPage, isLoading: serviceCoordinatorsLoading } =
        useWorkersQuery({
            regionIds: [region.id],
            roles: ['ROLE_SERVICE_MANAGER'],
            pageSize: 0,
        });

    const { t } = useTranslation();
    const ns = 'region.page.detail.worker.serviceManager';

    if (serviceCoordinatorsLoading) {
        return <LoadingLayout />;
    }
    return (
        <StretchedFlex byWidth vertical>
            <TitleWithIcon icon={<SolutionOutlined />} level={3}>
                {t(`${ns}.title`)}
            </TitleWithIcon>
            {serviceManagersPage && serviceManagersPage.workers.length > 0 ? (
                <StretchedFlex byWidth gap="large" wrap>
                    {serviceManagersPage?.workers.map((worker) => (
                        <UserBadge user={worker} />
                    ))}
                </StretchedFlex>
            ) : (
                <Empty styles={{ image: { height: 50 } }} />
            )}
        </StretchedFlex>
    );
};
