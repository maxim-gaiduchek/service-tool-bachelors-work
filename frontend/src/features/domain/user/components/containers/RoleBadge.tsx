import React from 'react';

import { UserOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { Role } from 'features/domain/user';

export interface RoleBadgeProps extends Omit<
    EntityBadgeProps,
    'icon' | 'children'
> {
    role: Role;
}

export const RoleBadge: React.FC<RoleBadgeProps> = ({
    role,
    ...badgeProps
}) => {
    const { t } = useTranslation('user', { keyPrefix: 'role' });
    return (
        <EntityBadge icon={<UserOutlined />} {...badgeProps}>
            {t(role)}
        </EntityBadge>
    );
};
