import { App, Form } from 'antd';
import { useTranslation } from 'react-i18next';

import { useFormModal } from 'components/forms';

import {
    ChatDto,
    ChatFormValues,
    useChatFormItems,
    useChatUpdateMutation,
} from 'features/domain/chat';

interface UseChatUpdateModalProps {
    chat: ChatDto;
}

export const useChatUpdateModal = ({ chat }: UseChatUpdateModalProps) => {
    const ns = 'chats:modal.form';
    const { notification } = App.useApp();
    const { t } = useTranslation('chats', { keyPrefix: 'modal.update' });

    const [form] = Form.useForm<ChatFormValues>();
    const formItemsProps = useChatFormItems({ ns, form, titleOnly: true });

    const { mutateAsync: updateChat, isPending: loading } =
        useChatUpdateMutation(chat.id, { errorTitle: () => t('error') });

    const onFinish = async ({ title }: ChatFormValues) => {
        await updateChat({ title: title?.trim() });
        notification.success({ title: t('success') });
    };

    return useFormModal<ChatFormValues>({
        defaultValue: { type: chat.type, title: chat.title },
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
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
