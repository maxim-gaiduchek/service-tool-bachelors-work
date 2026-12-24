import React from 'react';

import { CollapsedList } from 'components/containers';

import { RegionDto, RegionLink } from 'features/domain/region';

interface RegionsLinksColProps {
    regions?: RegionDto[];
}

export const RegionsLinksCol: React.FC<RegionsLinksColProps> = ({
    regions = [],
}) => (
    <CollapsedList
        values={regions.map((region) => (
            <RegionLink key={region.id} region={region} />
        ))}
    />
);
