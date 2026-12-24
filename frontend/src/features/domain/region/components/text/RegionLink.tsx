import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge } from 'components/text';

import { RegionDto } from 'features/domain/region';

export interface RegionLinkProps {
    region: Pick<RegionDto, 'id' | 'name'> &
        Partial<Pick<RegionDto, 'deleted'>>;
}

export const RegionLink: React.FC<RegionLinkProps> = ({
    region,
}: RegionLinkProps) => {
    const { id, name, deleted } = region;
    return (
        <EntityBadge to={PATHS.REGIONS.DETAIL(id)} deleted={deleted}>
            {name}
        </EntityBadge>
    );
};
