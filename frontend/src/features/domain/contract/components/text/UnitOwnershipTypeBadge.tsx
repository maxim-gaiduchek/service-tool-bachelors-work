import React from 'react';

import { TeamOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { UnitOwnershipType } from 'features/domain/contract';

interface UnitOwnershipTypeBadgeProps extends Omit<
    EntityBadgeProps,
    'icon' | 'children'
> {
    ownershipType: UnitOwnershipType;
}

export const UnitOwnershipTypeBadge: React.FC<UnitOwnershipTypeBadgeProps> = ({
    ownershipType,
    ...badgeProps
}) => {
    const { t } = useTranslation('contract', {
        keyPrefix: 'unitOwnershipType',
    });
    return (
        <EntityBadge icon={<TeamOutlined />} {...badgeProps}>
            {t(ownershipType)}
        </EntityBadge>
    );
};
