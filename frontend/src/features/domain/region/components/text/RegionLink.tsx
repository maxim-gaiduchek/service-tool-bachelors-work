import React from 'react';

import { PATHS } from 'app/router';
import { RegionDto } from 'features/domain/region';

import { LinkText } from 'components/text';

export interface RegionLinkProps {
    region: RegionDto;
}

export const RegionLink: React.FC<RegionLinkProps> = ({
    region,
}: RegionLinkProps) => {
    const { id, name, deleted } = region;
    return (
        <LinkText to={PATHS.REGIONS.DETAIL(id)} deleted={deleted}>
            {name}
        </LinkText>
    );
};
