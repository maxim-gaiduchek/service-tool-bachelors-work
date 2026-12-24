import React from 'react';

import { MessageOutlined } from '@ant-design/icons';
import { Button } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { InfoCard } from 'components/containers';
import { isPlainLeftClick } from 'utils/events';

import { ignoreRequestError } from 'features/errors';

import {
    useChatCreateMutation,
    useServiceRequestChatQuery,
} from 'features/domain/chat';
import { ServiceRequestDto } from 'features/domain/service-request';

interface ServiceRequestChatInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestChatInfoCard: React.FC<
    ServiceRequestChatInfoCardProps
> = ({ serviceRequest: { id } }) => {
    const {
        data: chat,
        isPending: isChatLoading,
        isError: isChatLoadingError,
        error: chatLoadingError,
    } = useServiceRequestChatQuery(id);

    const navigate = useNavigate();
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.chat',
    });
    const { mutateAsync: createChat, isPending: isChatCreating } =
        useChatCreateMutation({
            errorTitle: () => t('create.error'),
        });

    const onCreateChat = () =>
        createChat({ type: 'SERVICE_REQUEST', serviceRequest: { id } })
            .then((createdChat) =>
                navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(createdChat.id)),
            )
            .catch(ignoreRequestError);

    const chatPath = chat && PATHS.COMMUNICATIONS.CHATS.DETAIL(chat.id);

    const onOpenChat = (event: React.MouseEvent<HTMLElement>) => {
        if (!chatPath || !isPlainLeftClick(event)) {
            return;
        }
        event.preventDefault();
        navigate(chatPath);
    };

    const isNotFound = isChatLoadingError && chatLoadingError?.status === 404;
    const isForbidden = isChatLoadingError && chatLoadingError?.status === 403;
    const isUnknownError = isChatLoadingError && !isNotFound && !isForbidden;

    let button: React.ReactNode;
    if (isChatLoading || isChatCreating) {
        button = <Button loading disabled block size="large" />;
    } else if (chat) {
        button = (
            <Button
                type="primary"
                block
                size="large"
                href={chatPath}
                onClick={onOpenChat}
            >
                {t('redirect')}
            </Button>
        );
    } else if (isNotFound) {
        button = (
            <Button type="primary" block size="large" onClick={onCreateChat}>
                {t('create.title')}
            </Button>
        );
    } else if (isForbidden) {
        button = (
            <Button block size="large" disabled>
                {t('load.forbidden')}
            </Button>
        );
    } else if (isUnknownError) {
        button = (
            <Button block size="large" disabled>
                {t('load.error')}
            </Button>
        );
    } else {
        button = <Button loading disabled block size="large" />;
    }

    return (
        <InfoCard title={t('title')} icon={<MessageOutlined />}>
            {button}
        </InfoCard>
    );
};
