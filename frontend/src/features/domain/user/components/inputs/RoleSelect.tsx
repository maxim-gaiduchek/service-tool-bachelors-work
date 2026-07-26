import React from 'react';

import { UserOutlined, UserSwitchOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { Role, ROLES, rolesComparator } from 'features/domain/user';
import { useTranslation } from 'react-i18next';

import { TextWithIcon } from 'components/text';

interface RoleSelectProps extends SelectProps<Role> {
    rolesOptions?: Role[];
}

export const RoleSelect: React.FC<RoleSelectProps> = ({
    rolesOptions = [...ROLES],
    ...selectProps
}) => {
    const { t } = useTranslation();

    const roleSelectOptions = rolesOptions
        .toSorted(rolesComparator)
        .map((role) => ({
            value: role,
            label: (
                <TextWithIcon icon={<UserOutlined />}>
                    {t(`role.${role}`)}
                </TextWithIcon>
            ),
        }));

    return (
        <Select
            prefix={<UserSwitchOutlined />}
            options={roleSelectOptions}
            {...selectProps}
        />
    );
};
