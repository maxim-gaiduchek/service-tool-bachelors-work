import React from 'react';

import { CollapsedList } from 'components/containers';

import { LocationDto, LocationLink } from 'features/domain/location';

interface LocationsLinksColProps {
    locations?: LocationDto[];
}

export const LocationsLinksCol: React.FC<LocationsLinksColProps> = ({
    locations = [],
}) => (
    <CollapsedList
        values={locations.map((location) => (
            <LocationLink key={location.id} location={location} />
        ))}
    />
);
