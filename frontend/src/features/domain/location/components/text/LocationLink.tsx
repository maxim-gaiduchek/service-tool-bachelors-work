import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { LocationDto } from 'features/domain/location';

export interface LocationLinkProps extends Omit<
    EntityBadgeProps,
    'to' | 'deleted' | 'children'
> {
    location: Pick<LocationDto, 'id' | 'name'> &
        Partial<Pick<LocationDto, 'deleted'>>;
}

export const LocationLink: React.FC<LocationLinkProps> = ({
    location,
    ...badgeProps
}: LocationLinkProps) => {
    const { id, name, deleted } = location;
    return (
        <EntityBadge
            to={PATHS.LOCATIONS.DETAIL(id)}
            deleted={deleted}
            {...badgeProps}
        >
            {name}
        </EntityBadge>
    );
};
