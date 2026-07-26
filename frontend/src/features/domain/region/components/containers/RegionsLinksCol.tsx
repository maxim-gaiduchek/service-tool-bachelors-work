import React from 'react';

import { Space } from 'antd';
import { RegionDto, RegionLink } from 'features/domain/region';

interface RegionsLinksColProps {
    regions: RegionDto[];
}

export const RegionsLinksCol: React.FC<RegionsLinksColProps> = ({
    regions,
}) => (
    <Space vertical size={0}>
        {regions.map((region) => (
            <RegionLink region={region} />
        ))}
    </Space>
);
