import React, { useCallback } from 'react';

import {
    ContactsOutlined,
    DeleteOutlined,
    EditOutlined,
    ReloadOutlined,
    SaveOutlined,
    UserOutlined,
} from '@ant-design/icons';
import {
    App,
    Button,
    Col,
    Divider,
    Flex,
    Form,
    Input,
    Row,
    Space,
    Typography,
} from 'antd';
import { PATHS } from 'app/router';
import { useUser } from 'features/auth';
import {
    useAvatarDeleteMutation,
    useAvatarUploadModal,
} from 'features/domain/avatar';
import {
    buildUserName,
    UserAvatarContainer,
    UserSettingsDto,
    useUserSettingsMutation,
} from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ConfirmationButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { PageHeader } from 'components/text';
import { PHONE_PATTERN } from 'utils/patterns';

export const UserSettingsPage: React.FC = () => {
    const params = useParams<{ userId: string }>();
    const userId = Number(params.userId);
    const { user } = useUser();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'userSettingsPage';

    const [form] = Form.useForm<UserSettingsDto>();
    const { notification } = App.useApp();

    const { mutateAsync: updateUserSettings, isPending: isUpdatePending } =
        useUserSettingsMutation();

    const onReset = () => {
        form.setFieldsValue(user as UserSettingsDto);
    };
    const onSubmit = async (workerUpdate: UserSettingsDto) => {
        await updateUserSettings({
            id: userId,
            entity: workerUpdate,
        })
            .then((updatedUser) => {
                form.setFieldsValue(updatedUser);
                notification.success({
                    description: t(`${ns}.update.success`),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.update.error`),
                });
            });
    };

    const { mutateAsync: deleteAvatar } = useAvatarDeleteMutation();

    const onAvatarRemove = useCallback(async () => {
        try {
            await deleteAvatar({ userId });
            notification.success({
                description: t(`${ns}.avatar.delete.success`),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.avatar.delete.error`),
            });
            throw e;
        }
    }, [deleteAvatar, notification, t, userId]);

    const { modal: avatarUploadModal, show: showAvatarUploadModal } =
        useAvatarUploadModal();

    const onAvatarEdit = () => {
        showAvatarUploadModal();
    };

    if (user && userId !== user.id) {
        return <Navigate to={PATHS.USERS.SETTINGS(user.id)} replace />;
    }
    return (
        <StretchedFlex byWidth vertical gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[buildUserName(user, lang), t(`${ns}.title`)]}
            />
            <PageHeader
                title={t(`${ns}.title`)}
                path
                extraPath={[
                    {
                        path: buildUserName(user, lang),
                        linkTo: PATHS.USERS.DETAIL(user!.id),
                    },
                    {
                        path: 'settings',
                        translationPath: 'pagePath.users.settings.title',
                    },
                ]}
            />
            <Form
                form={form}
                initialValues={user}
                layout="vertical"
                style={{ height: '100%' }}
                onFinish={onSubmit}
            >
                <Flex
                    vertical
                    justify="space-between"
                    style={{ width: '100%', height: '100%' }}
                >
                    <Row gutter={24}>
                        <Col flex="20%">
                            <UserAvatarContainer
                                avatars={user?.avatars}
                                extra={
                                    <Space vertical style={{ width: '100%' }}>
                                        <Button
                                            style={{ width: '100%' }}
                                            type="primary"
                                            icon={<EditOutlined />}
                                            onClick={onAvatarEdit}
                                        >
                                            {t(`${ns}.avatar.updateButton`)}
                                        </Button>
                                        <ConfirmationButton
                                            title={t(
                                                `${ns}.avatar.delete.confirm`,
                                            )}
                                            onConfirm={onAvatarRemove}
                                            style={{ width: '100%' }}
                                            danger
                                            icon={<DeleteOutlined />}
                                        >
                                            {t(`${ns}.avatar.deleteButton`)}
                                        </ConfirmationButton>
                                    </Space>
                                }
                            />
                        </Col>

                        <Col flex="38%">
                            <Typography.Title level={4}>
                                <Space>
                                    <UserOutlined />
                                    {t(`${ns}.general.title`)}
                                </Space>
                            </Typography.Title>

                            <Form.Item
                                label={t(`${ns}.general.firstName`)}
                                name="firstName"
                                rules={[
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.firstName.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(`${ns}.validation.max`, {
                                            max: 255,
                                        }),
                                    },
                                ]}
                            >
                                <Input
                                    placeholder={t(`${ns}.general.firstName`)}
                                />
                            </Form.Item>

                            <Form.Item
                                label={t(`${ns}.general.lastName`)}
                                name="lastName"
                                rules={[
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.lastName.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(`${ns}.validation.max`, {
                                            max: 255,
                                        }),
                                    },
                                ]}
                            >
                                <Input
                                    placeholder={t(`${ns}.general.lastName`)}
                                />
                            </Form.Item>

                            <Form.Item
                                label={t(`${ns}.general.middleName`)}
                                name="middleName"
                                rules={[
                                    {
                                        max: 255,
                                        message: t(`${ns}.validation.max`, {
                                            max: 255,
                                        }),
                                    },
                                ]}
                            >
                                <Input
                                    placeholder={t(`${ns}.general.middleName`)}
                                />
                            </Form.Item>
                        </Col>

                        <Col
                            flex="none"
                            style={{
                                display: 'flex',
                                justifyContent: 'center',
                            }}
                        >
                            <Divider vertical style={{ height: '100%' }} />
                        </Col>

                        <Col flex="38%">
                            <Typography.Title level={4}>
                                <Space>
                                    <ContactsOutlined />
                                    {t(`${ns}.contacts.title`)}
                                </Space>
                            </Typography.Title>

                            <Form.Item
                                label={t(`${ns}.contacts.phone`)}
                                name="phone"
                                rules={[
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.phone.required`,
                                        ),
                                    },
                                    {
                                        pattern: PHONE_PATTERN,
                                        message: t(
                                            `${ns}.validation.phone.pattern`,
                                        ),
                                    },
                                ]}
                            >
                                <Input
                                    placeholder={t(`${ns}.contacts.phone`)}
                                />
                            </Form.Item>

                            <Form.Item
                                label={t(`${ns}.contacts.email`)}
                                name="email"
                                rules={[
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.email.required`,
                                        ),
                                    },
                                    {
                                        type: 'email',
                                        message: t(
                                            `${ns}.validation.email.invalid`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(`${ns}.validation.max`, {
                                            max: 255,
                                        }),
                                    },
                                ]}
                            >
                                <Input
                                    placeholder={t(`${ns}.contacts.email`)}
                                />
                            </Form.Item>
                        </Col>
                    </Row>

                    <Row>
                        <Form.Item>
                            <Space>
                                <Button
                                    type="primary"
                                    htmlType="submit"
                                    loading={isUpdatePending}
                                    icon={<SaveOutlined />}
                                >
                                    {t(`${ns}.submit`)}
                                </Button>
                                <Button
                                    danger
                                    loading={isUpdatePending}
                                    icon={<ReloadOutlined />}
                                    onClick={onReset}
                                >
                                    {t(`${ns}.reset`)}
                                </Button>
                            </Space>
                        </Form.Item>
                    </Row>
                </Flex>
            </Form>
            {avatarUploadModal}
        </StretchedFlex>
    );
};
