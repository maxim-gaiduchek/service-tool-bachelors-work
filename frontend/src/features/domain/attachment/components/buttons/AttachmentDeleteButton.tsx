import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import {
    AttachmentDto,
    useAttachmentDeleteMutation,
} from 'features/domain/attachment';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface AttachmentDeleteButtonProps {
    attachment: AttachmentDto;
}

export const AttachmentDeleteButton: React.FC<
    AttachmentDeleteButtonProps & PropsWithChildren
> = ({ attachment, children }) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation('attachment', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteAttachment } = useAttachmentDeleteMutation({
        errorTitle: () =>
            t('error', {
                serialNumber: attachment.serialNumber,
            }),
    });

    const onDelete = async () =>
        deleteAttachment({ id: attachment.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        serialNumber: attachment.serialNumber,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.TRUCKS.ATTACHMENTS.ROOT, { replace: true });
            })
            .catch(ignoreRequestError);

    return (
        <GuardedConfirmationButton
            roles={UNIT_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', {
                serialNumber: attachment.serialNumber,
            })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={attachment.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
