import React from 'react';

import { MessageOutlined } from '@ant-design/icons';
import { Button } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { isPlainLeftClick } from 'utils/events';

import { useUser } from 'features/auth';
import { ignoreRequestError } from 'features/errors';

import { useChatCreateMutation, useUserChatsQuery } from 'features/domain/chat';
import { UserDto, WORKER_ROLES } from 'features/domain/user';

interface PersonalChatButtonProps {
    user: Pick<UserDto, 'id' | 'deleted'>;
}

export const PersonalChatButton: React.FC<PersonalChatButtonProps> = ({
    user,
}) => {
    const { user: currentUser } = useUser();
    const navigate = useNavigate();
    const { t } = useTranslation('chats', { keyPrefix: 'personalChat' });

    const { data: chats, isPending } = useUserChatsQuery();
    const { mutateAsync: createChat, isPending: isCreating } =
        useChatCreateMutation({ errorTitle: () => t('create.error') });

    if (!currentUser || currentUser.id === user.id) {
        return null;
    }

    const chat = chats?.find(
        ({ type, members }) =>
            type === 'PERSONAL' &&
            members.some(({ user: member }) => member.id === user.id),
    );
    const canCreate =
        !user.deleted &&
        currentUser.roles.some((role) => WORKER_ROLES.includes(role));

    if (isPending || isCreating) {
        return <Button block loading disabled />;
    }

    if (chat) {
        const chatPath = PATHS.COMMUNICATIONS.CHATS.DETAIL(chat.id);
        const onOpen = (event: React.MouseEvent<HTMLElement>) => {
            if (!isPlainLeftClick(event)) {
                return;
            }
            event.preventDefault();
            navigate(chatPath);
        };
        return (
            <Button
                type="primary"
                block
                icon={<MessageOutlined />}
                href={chatPath}
                onClick={onOpen}
            >
                {t('open')}
            </Button>
        );
    }

    if (!canCreate) {
        return null;
    }

    const onCreate = () =>
        createChat({ type: 'PERSONAL', members: [{ user: { id: user.id } }] })
            .then((createdChat) =>
                navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(createdChat.id)),
            )
            .catch(ignoreRequestError);

    return (
        <Button
            type="primary"
            block
            icon={<MessageOutlined />}
            onClick={onCreate}
        >
            {t('create.title')}
        </Button>
    );
};
