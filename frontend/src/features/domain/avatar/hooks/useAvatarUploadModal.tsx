import { useCallback } from 'react';

import { App, UploadFile } from 'antd';
import { useUser } from 'features/auth';
import { useAvatarCreateMutation } from 'features/domain/avatar';
import { useTranslation } from 'react-i18next';

import { useFileUploadModal } from 'hooks/file';

export const useAvatarUploadModal = () => {
    const { notification } = App.useApp();
    const { user } = useUser();

    const { t } = useTranslation();
    const ns = 'avatar.upload';

    const { mutateAsync: createAvatar } = useAvatarCreateMutation();

    const onAvatarUpload = useCallback(
        async (files: UploadFile[]) => {
            try {
                const fileObj = files?.[0]?.originFileObj;
                if (!fileObj || !user) {
                    throw new Error('File or user is undefined or null');
                }
                const file =
                    fileObj instanceof File
                        ? fileObj
                        : new File([fileObj], files[0]?.name ?? 'avatar', {
                              type: (fileObj as Blob).type,
                          });
                await createAvatar({ userId: user.id, file })
                notification.success({
                    description: t(`${ns}.success`),
                });
            } catch (e) {
                notification.error({
                    description: t(`${ns}.error`),
                });
                throw e;
            }
        },
        [createAvatar, notification, t, user],
    );

    return useFileUploadModal({
        onFileUpload: onAvatarUpload,
        customUploadProps: {
            imageUpload: true,
            cutImage: true,
        },
        modalProps: {
            title: t(`${ns}.title`),
        },
    });
};
