import React from 'react';

import { EntityBadge } from 'components/text';

import { AttachmentLink } from 'features/domain/attachment';
import { TruckLink } from 'features/domain/truck';
import {
    formatUnitTitle,
    UnitErrorParamDto,
    UnitLinkInfo,
    UnitType,
} from 'features/domain/unit';

interface UnitErrorParamBadgeProps {
    unit?: UnitErrorParamDto;
    unitType?: UnitType;
}

export const UnitErrorParamBadge: React.FC<UnitErrorParamBadgeProps> = ({
    unit,
    unitType: unitTypeProp,
}) => {
    if (!unit) {
        return null;
    }
    const unitType = unitTypeProp ?? unit.unitType;
    const unitInfo: UnitLinkInfo = {
        id: unit.id,
        model: unit.model ? { ...unit.model, name: unit.model.name ?? '' } : '',
        serialNumber: unit.serialNumber,
        deleted: unit.deleted,
    };
    if (unitType === 'TRUCK') {
        return <TruckLink truck={unitInfo} />;
    }
    if (unitType === 'ATTACHMENT') {
        return <AttachmentLink attachment={unitInfo} />;
    }
    return (
        <EntityBadge deleted={unit.deleted}>
            {formatUnitTitle(unitInfo)}
        </EntityBadge>
    );
};
