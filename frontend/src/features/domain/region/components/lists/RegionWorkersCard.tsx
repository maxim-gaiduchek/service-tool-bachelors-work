import React, { ReactNode } from 'react';

import { CollapsedList, InfoCard } from 'components/containers';

import { RegionDto } from 'features/domain/region';
import { Role, UserBadge } from 'features/domain/user';
import { useWorkersQuery } from 'features/domain/worker';

interface RegionWorkersCardProps {
    region: RegionDto;
    workerRole: Role;
    title: ReactNode;
    icon: ReactNode;
}

export const RegionWorkersCard: React.FC<RegionWorkersCardProps> = ({
    region,
    workerRole,
    title,
    icon,
}) => {
    const { data: workersPage, isLoading } = useWorkersQuery({
        regionIds: [region.id],
        roles: [workerRole],
        pageSize: 0,
    });
    const workers = workersPage?.workers ?? [];

    return (
        <InfoCard
            title={title}
            icon={icon}
            loading={isLoading}
            empty={workers.length === 0}
        >
            <CollapsedList
                values={workers.map((worker) => (
                    <UserBadge key={worker.id} user={worker} />
                ))}
                maxVisible={10}
            />
        </InfoCard>
    );
};
