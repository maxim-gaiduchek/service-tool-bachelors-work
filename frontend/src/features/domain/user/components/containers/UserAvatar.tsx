import React from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Avatar, AvatarProps } from 'antd';

import { AvatarLinks } from 'features/domain/avatar';

export interface UserAvatarProps extends AvatarProps {
    avatars?: AvatarLinks;
}

export const UserAvatar: React.FC<UserAvatarProps> = ({
    avatars,
    ...avatarProps
}) => <Avatar src={avatars?.MEDIUM} icon={<UserOutlined />} {...avatarProps} />;
