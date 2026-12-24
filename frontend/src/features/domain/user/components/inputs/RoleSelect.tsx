import React from 'react';

import { UserSwitchOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';

import { Role, RoleBadge, ROLES, rolesComparator } from 'features/domain/user';

interface RoleSelectProps extends SelectProps<Role> {
    rolesOptions?: Role[];
}

export const RoleSelect: React.FC<RoleSelectProps> = ({
    rolesOptions = [...ROLES],
    ...selectProps
}) => {
    const roleSelectOptions = rolesOptions
        .toSorted(rolesComparator)
        .map((role) => ({
            value: role,
            label: <RoleBadge role={role} />,
        }));

    return (
        <Select
            prefix={<UserSwitchOutlined />}
            options={roleSelectOptions}
            {...selectProps}
        />
    );
};
