import React from 'react';

import { EquipmentTypeDto } from 'features/domain/equipment-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { DeletedStatus } from 'components/text';

interface EquipmentTypeBadgeProps {
    equipmentType: EquipmentTypeDto;
}

export const EquipmentTypeBadge: React.FC<EquipmentTypeBadgeProps> = ({
    equipmentType: { names, deleted },
}) => {
    const { lang } = useLanguageConfig();
    return (
        <DeletedStatus deleted={deleted}>
            {fetchTranslationOrFallback(names, lang)}
        </DeletedStatus>
    );
};
