import React from 'react';

import {
    DeleteOutlined,
    EditOutlined,
    ReloadOutlined,
    SaveOutlined,
} from '@ant-design/icons';
import { App, Button } from 'antd';
import { useTranslation } from 'react-i18next';

import { ConfirmationButton } from 'components/buttons';
import { Form, FormItems } from 'components/forms';

import { applyErrorFields, ignoreRequestError } from 'features/errors';

import {
    useAvatarDeleteMutation,
    useAvatarUploadModal,
} from 'features/domain/avatar';
import {
    UserAvatarContainer,
    UserDto,
    UserSettingsDto,
    useUserSettingsFormItems,
    useUserSettingsMutation,
} from 'features/domain/user';

import styles from './ProfileSettingsContainer.module.scss';

const SETTINGS_FIELDS: (keyof UserSettingsDto)[] = [
    'firstName',
    'lastName',
    'middleName',
    'phone',
    'email',
];

interface ProfileSettingsContainerProps {
    user: UserDto;
}

export const ProfileSettingsContainer: React.FC<
    ProfileSettingsContainerProps
> = ({ user }) => {
    const { t } = useTranslation('settings', { keyPrefix: 'profile' });

    const [form] = Form.useForm<UserSettingsDto>();
    const { notification } = App.useApp();

    const formItems = useUserSettingsFormItems({
        ns: 'settings:profile.form',
    });

    const { mutateAsync: updateUserSettings, isPending: isUpdatePending } =
        useUserSettingsMutation({ errorTitle: () => t('update.error') });
    const { mutateAsync: deleteAvatar } = useAvatarDeleteMutation({
        errorTitle: () => t('avatar.delete.error'),
    });
    const { modal: avatarUploadModal, show: showAvatarUploadModal } =
        useAvatarUploadModal();

    const values = Form.useWatch([], form);
    const dirty =
        !!values &&
        SETTINGS_FIELDS.some(
            (field) => (values[field] ?? '') !== (user[field] ?? ''),
        );

    const userAvatars =
        user.avatars && Object.keys(user.avatars).length > 0
            ? user.avatars
            : undefined;

    const onReset = () => {
        form.resetFields();
        form.setFieldsValue(user);
    };

    const onSubmit = (settings: UserSettingsDto) =>
        updateUserSettings({ id: user.id, entity: settings })
            .then((updatedUser) => {
                form.setFieldsValue(updatedUser);
                notification.success({ description: t('update.success') });
            })
            .catch((e) => {
                applyErrorFields(form, e);
                ignoreRequestError(e);
            });

    const onAvatarRemove = () =>
        deleteAvatar({ userId: user.id })
            .then(() => {
                notification.success({
                    description: t('avatar.delete.success'),
                });
            })
            .catch(ignoreRequestError);

    return (
        <>
            <Form<UserSettingsDto>
                form={form}
                initialValues={user}
                layout="vertical"
                onFinish={onSubmit}
            >
                <div className={styles.content}>
                    <div className={styles.avatar}>
                        <UserAvatarContainer
                            avatars={userAvatars}
                            extra={
                                <div className={styles.avatarActions}>
                                    <Button
                                        block
                                        type="primary"
                                        icon={<EditOutlined />}
                                        onClick={showAvatarUploadModal}
                                    >
                                        {t('avatar.updateButton')}
                                    </Button>
                                    {userAvatars && (
                                        <ConfirmationButton
                                            block
                                            danger
                                            icon={<DeleteOutlined />}
                                            title={t('avatar.delete.confirm')}
                                            description={t(
                                                'avatar.delete.confirmDescription',
                                            )}
                                            onConfirm={onAvatarRemove}
                                        >
                                            {t('avatar.deleteButton')}
                                        </ConfirmationButton>
                                    )}
                                </div>
                            }
                        />
                    </div>
                    <div className={styles.fields}>
                        <FormItems {...formItems} />
                        <div className={styles.actions}>
                            <Button
                                type="primary"
                                htmlType="submit"
                                disabled={!dirty}
                                loading={isUpdatePending}
                                icon={<SaveOutlined />}
                            >
                                {t('submit')}
                            </Button>
                            <Button
                                disabled={!dirty || isUpdatePending}
                                icon={<ReloadOutlined />}
                                onClick={onReset}
                            >
                                {t('reset')}
                            </Button>
                        </div>
                    </div>
                </div>
            </Form>
            {avatarUploadModal}
        </>
    );
};
