import React from 'react';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { EquipmentTypeDto } from 'features/domain/equipment-type';

interface EquipmentTypeBadgeProps extends Omit<
    EntityBadgeProps,
    'deleted' | 'children'
> {
    equipmentType: Pick<EquipmentTypeDto, 'names'> &
        Partial<Pick<EquipmentTypeDto, 'deleted'>>;
}

export const EquipmentTypeBadge: React.FC<EquipmentTypeBadgeProps> = ({
    equipmentType: { names, deleted },
    ...badgeProps
}) => {
    const { lang } = useLanguageConfig();
    return (
        <EntityBadge deleted={deleted} {...badgeProps}>
            {fetchTranslationOrFallback(names, lang)}
        </EntityBadge>
    );
};
