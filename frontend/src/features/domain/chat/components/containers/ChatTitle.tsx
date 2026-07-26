import React from 'react';

import { Space, Typography } from 'antd';
import { PATHS } from 'app/router';
import { useUser } from 'features/auth';
import { ChatDto } from 'features/domain/chat';
import { buildUserName } from 'features/domain/user';
import { Lang, useLanguageConfig } from 'features/lang';
import { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';

import { LinkText } from 'components/text';

interface ChatTitleProps {
    chat: ChatDto;
    fullInfo?: boolean;
}

const StrongText: React.FC<React.PropsWithChildren> = ({ children }) => (
    <Typography.Text strong ellipsis>
        {children}
    </Typography.Text>
);

const Separator: React.FC = () => <StrongText>|</StrongText>;

export const fetchChatTitle = (
    chat: ChatDto,
    userId: number,
    lang: Lang,
    t: TFunction,
    fullInfo: boolean = false,
): string => {
    const ns = 'chat.page.root.list.item.title';

    if (chat.type === 'GROUP') {
        return chat.title ?? t(`${ns}.chatType`, { type: chat.type });
    }

    if (chat.type === 'SERVICE_REQUEST' && chat.serviceRequest) {
        const { id: requestId, createdByContactPerson } = chat.serviceRequest;

        if (!fullInfo || userId === createdByContactPerson.id) {
            return t(`${ns}.requestShort`, { id: requestId });
        }

        const userName = buildUserName(createdByContactPerson, lang);
        const companyName = createdByContactPerson.company?.name;

        return [
            t(`${ns}.requestShort`, { id: requestId }),
            userName,
            companyName,
        ]
            .filter(Boolean)
            .join(' | ');
    }

    const otherMember = chat.members.find(
        (member) => member.user.id !== userId,
    );

    if (!otherMember) {
        return t(`${ns}.chatType`, { type: chat.type });
    }

    const otherUser = otherMember.user;
    const userName = buildUserName(otherUser, lang);

    return userName?.length
        ? userName
        : t(`${ns}.userWithId`, { id: otherUser.id });
};

export const ChatTitle: React.FC<ChatTitleProps> = ({
    chat,
    fullInfo = false,
}) => {
    const { user } = useUser();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();

    const userId = user!.id;
    const ns = 'chat.page.root.list.item.title';

    if (chat.type === 'GROUP') {
        return <StrongText>{chat.title}</StrongText>;
    }

    if (chat.type === 'SERVICE_REQUEST' && chat.serviceRequest) {
        const { id: requestId, createdByContactPerson: contactPerson } =
            chat.serviceRequest;

        const requestLink = (
            <LinkText
                to={PATHS.SERVICE.REQUESTS.DETAIL(requestId)}
                target="_blank"
            >
                #{requestId}
            </LinkText>
        );

        if (!fullInfo) {
            return (
                <StrongText>
                    {t(`${ns}.requestShort`, { id: requestId })}
                </StrongText>
            );
        }

        if (userId === contactPerson.id) {
            return (
                <Space align="center">
                    <StrongText>{t(`${ns}.request`)}</StrongText>
                    {requestLink}
                </Space>
            );
        }

        const userName = buildUserName(contactPerson, lang);
        const { company } = contactPerson;
        return (
            <Space align="center">
                <StrongText>{t(`${ns}.request`)}</StrongText>
                {requestLink}
                <Separator />
                <LinkText
                    to={PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(contactPerson.id)}
                    target="_blank"
                >
                    {userName}
                </LinkText>
                <Separator />
                <LinkText
                    to={PATHS.COMPANIES.DETAIL(company.id)}
                    deleted={company.deleted}
                    target="_blank"
                >
                    {company.name}
                </LinkText>
            </Space>
        );
    }

    const title = fetchChatTitle(chat, userId, lang, t, fullInfo);
    return <StrongText>{title}</StrongText>;
};
