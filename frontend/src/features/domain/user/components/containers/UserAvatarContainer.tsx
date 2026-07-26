import React, { ReactNode } from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Flex, Image } from 'antd';
import { AvatarLinks } from 'features/domain/avatar';

import { InfoCard } from 'components/containers';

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
        <InfoCard styles={{ body: { padding: 5 } }}>
            <Flex
                vertical
                gap="middle"
                style={{ width: '100%' }}
                align="center"
            >
                {avatarLink ? (
                    <Image
                        src={avatarLink}
                        preview={false}
                        width="100%"
                        style={{
                            width: '100%',
                            height: 'auto',
                            display: 'block',
                        }}
                    />
                ) : (
                    <div
                        style={{
                            width: '100%',
                            aspectRatio: '1 / 1',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                        }}
                    >
                        <UserOutlined style={{ fontSize: 80 }} />
                    </div>
                )}
                {extra}
            </Flex>
        </InfoCard>
    );
};
