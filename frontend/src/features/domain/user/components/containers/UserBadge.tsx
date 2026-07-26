import React from 'react';

import { Space } from 'antd';
import { PATHS } from 'app/router';
import { UserAvatar } from 'features/domain/user/components/containers/UserAvatar';
import {
    buildUserName,
    UserDto,
    WORKER_ROLES,
} from 'features/domain/user/index';
import { useLanguageConfig } from 'features/lang';

import { LinkText } from 'components/text';

interface UserBadgeProps {
    user: UserDto;
    showAvatar?: boolean;
}

export const UserBadge: React.FC<UserBadgeProps> = ({
    user,
    showAvatar = true,
}) => {
    const { lang } = useLanguageConfig();
    let path: string;

    if (user.roles.some((role) => WORKER_ROLES.includes(role))) {
        path = PATHS.SERVICE.WORKERS.DETAIL(user.id);
    } else if (user.roles.includes('ROLE_COMPANY_CONTACT_PERSON')) {
        path = PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(user.id);
    } else {
        path = PATHS.USERS.DETAIL(user.id);
    }

    if (!showAvatar) {
        return <LinkText to={path}>{buildUserName(user, lang)}</LinkText>;
    }

    return (
        <Space>
            <UserAvatar avatars={user.avatars} />
            <LinkText to={path}>{buildUserName(user, lang)}</LinkText>
        </Space>
    );
};
