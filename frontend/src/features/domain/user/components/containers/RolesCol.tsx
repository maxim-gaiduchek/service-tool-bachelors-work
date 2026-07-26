import React from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { Role, rolesComparator } from 'features/domain/user';
import { useTranslation } from 'react-i18next';

import { TextWithIcon } from 'components/text';

interface RolesColProps {
    roles: Role[];
}

export const RolesCol: React.FC<RolesColProps> = ({ roles }) => {
    const { t } = useTranslation();
    const sortedRoles = roles.toSorted(rolesComparator);
    return (
        <Space vertical size={0}>
            {sortedRoles.map((role) => (
                <TextWithIcon icon={<UserOutlined />}>
                    {t(`role.${role}`)}
                </TextWithIcon>
            ))}
        </Space>
    );
};
