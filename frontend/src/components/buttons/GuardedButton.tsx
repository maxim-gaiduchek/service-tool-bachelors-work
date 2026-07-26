import React from 'react';

import { Button, ButtonProps } from 'antd';
import { useUser } from 'features/auth';
import { Role, UserDto } from 'features/domain/user';

export type GuardingStrategy = 'HIDE' | 'DISABLE';

export interface GuardedButtonProps extends ButtonProps {
    roles?: Role[];
    guardingStrategy?: GuardingStrategy;
}

export const hasAccess = (
    user: UserDto | undefined,
    roles: Role[] | undefined,
) => !roles || roles.length === 0 || (user && roles.includes(user.currentRole));

export const GuardedButton: React.FC<GuardedButtonProps> = ({
    roles,
    guardingStrategy = 'HIDE',
    ...buttonProps
}) => {
    const { user } = useUser();
    const access = hasAccess(user, roles);

    if (!access && guardingStrategy === 'HIDE') {
        return null;
    }

    return (
        <Button
            {...buttonProps}
            disabled={
                (!access && guardingStrategy === 'DISABLE') ||
                buttonProps.disabled
            }
            onClick={access ? buttonProps.onClick : undefined}
        />
    );
};
