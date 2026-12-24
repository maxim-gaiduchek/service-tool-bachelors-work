import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { formatUnitTitle, UnitLinkInfo } from 'features/domain/unit';

interface TruckLinkProps extends Omit<EntityBadgeProps, 'to' | 'children'> {
    truck: UnitLinkInfo;
}

export const TruckLink: React.FC<TruckLinkProps> = ({
    truck,
    ...badgeProps
}) => (
    <EntityBadge to={PATHS.TRUCKS.DETAIL(truck.id)} {...badgeProps}>
        {formatUnitTitle(truck)}
    </EntityBadge>
);
