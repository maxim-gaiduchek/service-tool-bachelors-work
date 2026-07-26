import React from 'react';

import {
    InfoCircleOutlined,
    MailOutlined,
    PhoneOutlined,
    SettingOutlined,
} from '@ant-design/icons';
import { PATHS } from 'app/router';
import { useUser } from 'features/auth';
import { UserDto } from 'features/domain/user';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';
import { LinkIcon } from 'components/text';

interface UserContainerProps {
    user: UserDto;
}

export const UserContactsInfoCard: React.FC<UserContainerProps> = ({
    user,
}) => {
    const { user: currentUser } = useUser();
    const self = currentUser!.id === user.id;

    const { t } = useTranslation();
    const ns = 'user.page.detail.contacts';

    const infoCardExtra = self && (
        <LinkIcon
            to={PATHS.USERS.SETTINGS(currentUser!.id)}
            icon={<SettingOutlined />}
        />
    );
    const items: InfoCardProps['listItems'] = [
        {
            icon: <MailOutlined />,
            title: `${t(`${ns}.email`)}:`,
            value: user.email || '-',
        },
        {
            icon: <PhoneOutlined />,
            title: `${t(`${ns}.phone`)}:`,
            value: user.phone || '-',
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<InfoCircleOutlined />}
            listItems={items}
            cardExtra={infoCardExtra}
        />
    );
};
