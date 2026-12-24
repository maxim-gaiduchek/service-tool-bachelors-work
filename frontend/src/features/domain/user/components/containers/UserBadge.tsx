import React from 'react';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { useLanguageConfig } from 'features/lang';

import {
    buildUserName,
    buildUserProfilePath,
    UserAvatar,
    UserDto,
    UserName,
} from 'features/domain/user';

export type UserBadgeUser = UserName &
    Pick<UserDto, 'id'> &
    Partial<Pick<UserDto, 'roles' | 'avatars' | 'deleted'>>;

interface UserBadgeProps extends Omit<
    EntityBadgeProps,
    'to' | 'icon' | 'children'
> {
    user: UserBadgeUser;
    showAvatar?: boolean;
}

export const UserBadge: React.FC<UserBadgeProps> = ({
    user,
    showAvatar = true,
    ...badgeProps
}) => {
    const { lang } = useLanguageConfig();
    const icon = showAvatar ? (
        <UserAvatar avatars={user.avatars} size="small" />
    ) : undefined;

    return (
        <EntityBadge
            to={buildUserProfilePath(user.id, user.roles)}
            deleted={user.deleted}
            icon={icon}
            {...badgeProps}
        >
            {buildUserName(user, lang)}
        </EntityBadge>
    );
};
