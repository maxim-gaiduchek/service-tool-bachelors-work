import React from 'react';

import {
    CheckCircleOutlined,
    InfoCircleOutlined,
    MailOutlined,
    PhoneOutlined,
    SettingOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';
import { DeletedStatus, LinkIcon } from 'components/text';

import { useUser } from 'features/auth';

import { UserDto } from 'features/domain/user';

interface UserContainerProps {
    user: UserDto;
}

export const UserContactsInfoCard: React.FC<UserContainerProps> = ({
    user,
}) => {
    const { user: currentUser } = useUser();
    const self = currentUser!.id === user.id;

    const { t } = useTranslation('user', { keyPrefix: 'page.detail.contacts' });

    const infoCardExtra = self && (
        <LinkIcon
            to={PATHS.USERS.SETTINGS(currentUser!.id)}
            icon={<SettingOutlined />}
        />
    );
    const items: InfoCardProps['listItems'] = [
        {
            icon: <MailOutlined />,
            title: `${t('email')}:`,
            value: user.email || '-',
        },
        {
            icon: <PhoneOutlined />,
            title: `${t('phone')}:`,
            value: user.phone || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t('status')}:`,
            value: <DeletedStatus deleted={!!user.deleted} />,
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<InfoCircleOutlined />}
            listItems={items}
            cardExtra={infoCardExtra}
        />
    );
};
