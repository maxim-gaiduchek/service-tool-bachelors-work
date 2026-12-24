import React from 'react';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ManufacturerDto } from 'features/domain/manufacturer';

interface ManufacturerBadgeProps extends Omit<
    EntityBadgeProps,
    'deleted' | 'children'
> {
    manufacturer: Pick<ManufacturerDto, 'name'> &
        Partial<Pick<ManufacturerDto, 'deleted'>>;
}

export const ManufacturerBadge: React.FC<ManufacturerBadgeProps> = ({
    manufacturer: { name, deleted },
    ...badgeProps
}) => (
    <EntityBadge deleted={deleted} {...badgeProps}>
        {name}
    </EntityBadge>
);
