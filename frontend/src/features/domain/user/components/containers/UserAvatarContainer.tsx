import React, { ReactNode } from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Image } from 'antd';

import { InfoCard } from 'components/containers';

import { AvatarLinks } from 'features/domain/avatar';

import styles from './UserAvatarContainer.module.scss';

interface UserAvatarContainerProps {
    avatars?: AvatarLinks;
    extra?: ReactNode;
}

export const UserAvatarContainer: React.FC<UserAvatarContainerProps> = ({
    avatars,
    extra,
}) => {
    const avatarLink = avatars?.BIG;
    return (
        <InfoCard classNames={{ body: styles.body }}>
            <div className={styles.content}>
                {avatarLink ? (
                    <Image
                        src={avatarLink}
                        preview={false}
                        rootClassName={styles.imageRoot}
                        className={styles.image}
                    />
                ) : (
                    <div className={styles.placeholder}>
                        <UserOutlined />
                    </div>
                )}
                {extra}
            </div>
        </InfoCard>
    );
};
