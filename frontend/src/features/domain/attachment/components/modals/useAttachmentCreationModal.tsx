import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    AttachmentDto,
    CreateAttachmentDto,
    useAttachmentCreateMutation,
} from 'features/domain/attachment';
import { toUnitCopyValues, toUnitWriteDto } from 'features/domain/unit';

import { useAttachmentFormModal } from './useAttachmentFormModal';

interface UseAttachmentCreationModalProps {
    copyFrom?: AttachmentDto;
}

export const useAttachmentCreationModal = ({
    copyFrom,
}: UseAttachmentCreationModalProps = {}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('attachment', { keyPrefix: 'modal.create' });
    const { mutateAsync: createAttachment, isPending: loading } =
        useAttachmentCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateAttachmentDto) => {
        const resultDto = await createAttachment(toUnitWriteDto(dto));
        notification.success({
            description: t('success', {
                serialNumber: resultDto.serialNumber,
            }),
        });
    };

    return useAttachmentFormModal({
        copyFromEntityId: copyFrom?.id,
        defaultValue: copyFrom && toUnitCopyValues(copyFrom),
        modalProps: {
            title: t(copyFrom ? 'copyTitle' : 'title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
