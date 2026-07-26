import React from 'react';

import { Space } from 'antd';
import { LocationDto, LocationLink } from 'features/domain/location';

interface LocationsLinksColProps {
    locations: LocationDto[];
}

export const LocationsLinksCol: React.FC<LocationsLinksColProps> = ({
    locations,
}) => (
    <Space vertical size={0}>
        {locations.map((location) => (
            <LocationLink location={location} />
        ))}
    </Space>
);
