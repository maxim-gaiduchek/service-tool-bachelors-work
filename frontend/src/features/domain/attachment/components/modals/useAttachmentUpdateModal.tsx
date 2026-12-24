import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    AttachmentDto,
    UpdateAttachmentDto,
    useAttachmentUpdateMutation,
} from 'features/domain/attachment';
import { toUnitWriteDto } from 'features/domain/unit';

import { useAttachmentFormModal } from './useAttachmentFormModal';

interface UseAttachmentUpdateModalHook {
    attachment: AttachmentDto;
}

export const useAttachmentUpdateModal = ({
    attachment,
}: UseAttachmentUpdateModalHook) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('attachment', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateAttachment, isPending: loading } =
        useAttachmentUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateAttachmentDto) => {
        const resultDto = await updateAttachment({
            id: attachment.id,
            entity: toUnitWriteDto(dto),
        });
        notification.success({
            description: t('success', {
                serialNumber: resultDto.serialNumber,
            }),
        });
    };

    return useAttachmentFormModal({
        entityId: attachment.id,
        defaultValue: attachment,
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
