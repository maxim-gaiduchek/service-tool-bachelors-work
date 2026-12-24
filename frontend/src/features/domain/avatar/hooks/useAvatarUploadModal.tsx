import { useCallback } from 'react';

import { App, UploadFile } from 'antd';
import { useTranslation } from 'react-i18next';

import { useFileUploadModal } from 'hooks/file';

import { useUser } from 'features/auth';

import { AvatarDto, useAvatarCreateMutation } from 'features/domain/avatar';

export interface UseAvatarUploadModal {
    onUpload?: (avatar: AvatarDto) => void;
}

export const useAvatarUploadModal = ({
    onUpload,
}: UseAvatarUploadModal = {}) => {
    const { notification } = App.useApp();
    const { user } = useUser();

    const { t } = useTranslation('avatar', { keyPrefix: 'upload' });

    const { mutateAsync: createAvatar } = useAvatarCreateMutation({
        errorTitle: () => t('error'),
    });

    const onAvatarUpload = useCallback(
        async (files: UploadFile[]) => {
            const file = files[0]?.originFileObj;
            if (!file || !user) {
                return;
            }
            const avatar = await createAvatar({ userId: user.id, file });
            notification.success({
                description: t('success'),
            });
            onUpload?.(avatar);
        },
        [createAvatar, notification, onUpload, t, user],
    );

    return useFileUploadModal({
        onFileUpload: onAvatarUpload,
        customUploadProps: {
            imageUpload: true,
            cutImage: true,
        },
        modalProps: {
            title: t('title'),
        },
    });
};
