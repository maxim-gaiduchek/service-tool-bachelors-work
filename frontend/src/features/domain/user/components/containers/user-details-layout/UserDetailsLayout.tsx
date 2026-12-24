import React, { PropsWithChildren, ReactNode } from 'react';

import { AvatarLinks } from 'features/domain/avatar';
import { UserAvatarContainer } from 'features/domain/user/components/containers/UserAvatarContainer';

import styles from './UserDetailsLayout.module.scss';

interface UserDetailsLayoutProps extends PropsWithChildren {
    avatars?: AvatarLinks;
    avatarExtra?: ReactNode;
}

export const UserDetailsLayout: React.FC<UserDetailsLayoutProps> = ({
    avatars,
    avatarExtra,
    children,
}) => (
    <div className={styles.layout}>
        <div className={styles.avatar}>
            <UserAvatarContainer avatars={avatars} extra={avatarExtra} />
        </div>
        <div className={styles.cards}>{children}</div>
    </div>
);
