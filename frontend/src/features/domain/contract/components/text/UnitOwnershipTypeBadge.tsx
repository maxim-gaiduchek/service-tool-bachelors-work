import React from 'react';

import { TeamOutlined } from '@ant-design/icons';
import { TextProps } from 'antd/es/typography/Text';
import { UnitOwnershipType } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { TextWithIcon } from 'components/text';

interface UnitOwnershipTypeBadgeProps extends TextProps {
    ownershipType: UnitOwnershipType;
}

export const UnitOwnershipTypeBadge: React.FC<UnitOwnershipTypeBadgeProps> = ({
    ownershipType,
    ...textProps
}) => {
    const { t } = useTranslation('contract', {
        keyPrefix: 'unitOwnershipType',
    });
    return (
        <TextWithIcon icon={<TeamOutlined />} {...textProps}>
            {t(ownershipType)}
        </TextWithIcon>
    );
};
