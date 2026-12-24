import React, { ReactNode } from 'react';

import { ToolOutlined, TruckOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { UnitType } from 'features/domain/unit';

const unitTypeToIcon: Record<UnitType, ReactNode> = {
    TRUCK: <TruckOutlined />,
    ATTACHMENT: <ToolOutlined />,
};

interface UnitTypeBadgeProps extends Omit<
    EntityBadgeProps,
    'icon' | 'children'
> {
    unitType: UnitType;
}

export const UnitTypeBadge: React.FC<UnitTypeBadgeProps> = ({
    unitType,
    ...badgeProps
}) => {
    const { t } = useTranslation('unit', { keyPrefix: 'unitType' });
    return (
        <EntityBadge icon={unitTypeToIcon[unitType]} {...badgeProps}>
            {t(unitType)}
        </EntityBadge>
    );
};
