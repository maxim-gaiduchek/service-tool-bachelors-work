import React from 'react';

import { ManufacturerDto } from 'features/domain/manufacturer';

import { DeletedStatus } from 'components/text';

interface ManufacturerBadgeProps {
    manufacturer: ManufacturerDto;
}

export const ManufacturerBadge: React.FC<ManufacturerBadgeProps> = ({
    manufacturer: { name, deleted },
}) => <DeletedStatus deleted={deleted}>{name}</DeletedStatus>;
