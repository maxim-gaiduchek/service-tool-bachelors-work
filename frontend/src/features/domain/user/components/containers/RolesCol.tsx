import React from 'react';

import { Space } from 'antd';

import { Role, RoleBadge, rolesComparator } from 'features/domain/user';

interface RolesColProps {
    roles: Role[];
}

export const RolesCol: React.FC<RolesColProps> = ({ roles }) => {
    const sortedRoles = roles.toSorted(rolesComparator);
    return (
        <Space vertical size={0}>
            {sortedRoles.map((role) => (
                <RoleBadge key={`roles-col-role-${role}`} role={role} />
            ))}
        </Space>
    );
};
