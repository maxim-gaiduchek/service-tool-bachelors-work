import React from 'react';

import { PATHS } from 'app/router';
import { LocationDto } from 'features/domain/location';

import { LinkText } from 'components/text';

export interface LocationLinkProps {
    location: LocationDto;
}

export const LocationLink: React.FC<LocationLinkProps> = ({
    location,
}: LocationLinkProps) => {
    const { id, name, deleted } = location;
    return (
        <LinkText to={PATHS.LOCATIONS.DETAIL(id)} deleted={deleted}>
            {name}
        </LinkText>
    );
};
