import React from 'react';

import { Button, ButtonProps, Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { useUser } from 'features/auth';

import { Role, UserDto } from 'features/domain/user';

export type GuardingStrategy = 'HIDE' | 'DISABLE';

export type ButtonHint = 'edit' | 'copy' | 'delete';

export interface GuardedButtonProps extends ButtonProps {
    roles?: Role[];
    guardingStrategy?: GuardingStrategy;
    hint?: ButtonHint;
}

export const hasAccess = (
    user: UserDto | undefined,
    roles: Role[] | undefined,
) => !roles || roles.length === 0 || (user && roles.includes(user.currentRole));

export const GuardedButton: React.FC<GuardedButtonProps> = ({
    roles,
    guardingStrategy = 'HIDE',
    hint,
    ...buttonProps
}) => {
    const { user } = useUser();
    const { t } = useTranslation('common', { keyPrefix: 'buttonHint' });
    const access = hasAccess(user, roles);
    const hintText = hint && !buttonProps.children ? t(hint) : undefined;

    if (!access && guardingStrategy === 'HIDE') {
        return null;
    }

    const button = (
        <Button
            aria-label={hintText}
            {...buttonProps}
            disabled={
                (!access && guardingStrategy === 'DISABLE') ||
                buttonProps.disabled
            }
            onClick={access ? buttonProps.onClick : undefined}
        />
    );

    return hintText ? <Tooltip title={hintText}>{button}</Tooltip> : button;
};
