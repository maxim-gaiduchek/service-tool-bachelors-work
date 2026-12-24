import { App, Form } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { useFormModal } from 'components/forms';

import {
    ChatFormValues,
    ChatType,
    CreateChatDto,
    useChatCreateMutation,
    useChatFormItems,
} from 'features/domain/chat';

const CHAT_CREATION_MODAL_WIDTH = 640;

interface UseChatCreationModalProps {
    allowedTypes: ChatType[];
}

const toCreateChatDto = ({
    type,
    title,
    members,
    member,
    serviceRequestId,
}: ChatFormValues): CreateChatDto => {
    const users = type === 'PERSONAL' ? [member] : (members ?? []);
    return {
        type,
        title: type === 'GROUP' ? title?.trim() : undefined,
        serviceRequest:
            type === 'SERVICE_REQUEST' && serviceRequestId
                ? { id: serviceRequestId }
                : undefined,
        members:
            type === 'SERVICE_REQUEST'
                ? undefined
                : users
                      .filter((user) => !!user)
                      .map((user) => ({ user: { id: user.id } })),
    };
};

export const useChatCreationModal = ({
    allowedTypes,
}: UseChatCreationModalProps) => {
    const ns = 'chats:modal.form';
    const { notification } = App.useApp();
    const navigate = useNavigate();
    const { t } = useTranslation('chats', { keyPrefix: 'modal.create' });

    const [form] = Form.useForm<ChatFormValues>();
    const formItemsProps = useChatFormItems({ ns, form, allowedTypes });

    const { mutateAsync: createChat, isPending: loading } =
        useChatCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (values: ChatFormValues) => {
        const chat = await createChat(toCreateChatDto(values));
        notification.success({ title: t('success') });
        navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(chat.id), {
            state: { openedFromChats: true },
        });
    };

    return useFormModal<ChatFormValues>({
        defaultValue: { type: allowedTypes[0] },
        modalProps: {
            title: t('title'),
            width: CHAT_CREATION_MODAL_WIDTH,
            confirmLoading: loading,
            destroyOnHidden: true,
        },
        formProps: {
            layout: 'vertical',
            form,
            formItemsProps,
            onFinish,
            disabled: loading,
        },
    });
};
