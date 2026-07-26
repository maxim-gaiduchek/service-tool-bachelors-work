import React from 'react';

import { MessageOutlined } from '@ant-design/icons';
import { App, Button } from 'antd';
import { PATHS } from 'app/router';
import {
    useServiceRequestChatCreateMutation,
    useServiceRequestChatQuery,
} from 'features/domain/chat';
import { ServiceRequestDto } from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { InfoCard } from 'components/containers';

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

    const { mutateAsync: createChat, isPending: isChatCreating } =
        useServiceRequestChatCreateMutation();

    const navigate = useNavigate();

    const { notification } = App.useApp();
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.chat';

    const onCreateChat = async () => {
        try {
            const createdChat = await createChat({ serviceRequest: { id } });
            navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(createdChat.id));
        } catch {
            notification.error({
                description: t(`${ns}.create.error`),
            });
        }
    };

    const onOpenChat = () => {
        if (!chat) {
            return;
        }
        navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(chat.id));
    };

    const isNotFound = isChatLoadingError && chatLoadingError?.status === 404;
    const isUnknownError = isChatLoadingError && !isNotFound;

    let button: React.ReactNode;
    if (isChatLoading || isChatCreating) {
        button = <Button loading disabled block size="large" />;
    } else if (chat) {
        button = (
            <Button type="primary" block size="large" onClick={onOpenChat}>
                {t(`${ns}.redirect`)}
            </Button>
        );
    } else if (isNotFound) {
        button = (
            <Button type="primary" block size="large" onClick={onCreateChat}>
                {t(`${ns}.create.title`)}
            </Button>
        );
    } else if (isUnknownError) {
        button = (
            <Button block size="large" disabled>
                {t(`${ns}.load.error`)}
            </Button>
        );
    } else {
        button = <Button loading disabled block size="large" />;
    }

    return (
        <InfoCard title={t(`${ns}.title`)} icon={<MessageOutlined />}>
            {button}
        </InfoCard>
    );
};
