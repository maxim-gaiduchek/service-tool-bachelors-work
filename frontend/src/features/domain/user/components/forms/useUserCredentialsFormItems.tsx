import { useEffect } from 'react';

import {
    LockOutlined,
    SignatureOutlined,
    ThunderboltOutlined,
    UnlockOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Alert, Checkbox, FormInstance, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormProps, NamePath } from 'components/forms';
import { TextWithIcon } from 'components/text';

interface UseUserCredentialsFormItemsProps<T> {
    form?: FormInstance<T>;
    createCredentials?: boolean;
    updateCredentials?: boolean;
}

export const useUserCredentialsFormItems = <T,>({
    form,
    createCredentials = false,
    updateCredentials = false,
}: UseUserCredentialsFormItemsProps<T> = {}):
    | FormProps<T>['formItemsProps']
    | null => {
    const authEnabled = Form.useWatch('authEnabled', form);
    const generatePassword = Form.useWatch('generatePassword', form);
    const email = Form.useWatch('email', form);
    const login = Form.useWatch('login', form);

    const { t } = useTranslation();
    const ns = 'user.modal.credentials';

    const credentialsDisabled = !authEnabled;
    const passwordDisabled = credentialsDisabled || !!generatePassword;

    const loginRequired = !!authEnabled && createCredentials;
    const passwordRequired =
        !!authEnabled && createCredentials && !generatePassword;

    useEffect(() => {
        if (!form) {
            return;
        }
        if (!authEnabled) {
            form.setFieldValue('generatePassword' as NamePath<T>, false);
            form.setFieldValue('login' as NamePath<T>, undefined);
            form.setFieldValue('password' as NamePath<T>, undefined);
            return;
        }
        if (generatePassword) {
            form.setFieldValue('password' as NamePath<T>, undefined);
        }
    }, [authEnabled, form, generatePassword]);

    useEffect(() => {
        if (!form || !authEnabled) {
            return;
        }
        if (!login && email && createCredentials) {
            form.setFieldValue('login' as NamePath<T>, email);
        }
    }, [authEnabled, createCredentials, email, form]);

    if (!createCredentials && !updateCredentials) {
        return null;
    }

    return {
        ns,
        rows: [
            {
                title: t(`${ns}.title`),
                icon: <LockOutlined />,
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'authEnabled',
                                name: 'authEnabled',
                                label: false,
                                valuePropName: 'checked',
                                children: (
                                    <Checkbox>
                                        <TextWithIcon icon={<UnlockOutlined />}>
                                            {t(`${ns}.authEnabled`)}
                                        </TextWithIcon>
                                    </Checkbox>
                                ),
                            },
                            {
                                type: 'regularItem',
                                children: updateCredentials && (
                                    <Alert
                                        type="warning"
                                        showIcon
                                        title={t(`${ns}.updateHint`)}
                                        style={{
                                            marginBottom: 24,
                                        }}
                                    />
                                ),
                            },
                            {
                                field: 'generatePassword',
                                name: 'generatePassword',
                                label: false,
                                valuePropName: 'checked',
                                children: (
                                    <Checkbox disabled={credentialsDisabled}>
                                        <TextWithIcon
                                            icon={<ThunderboltOutlined />}
                                        >
                                            {t(`${ns}.generatePassword`)}
                                        </TextWithIcon>
                                    </Checkbox>
                                ),
                            },
                        ],
                    },
                ],
            },
            {
                gutter: 16,
                withDividers: false,
                cols: [
                    {
                        span: 12,
                        items: [
                            {
                                field: 'login',
                                label: t(`${ns}.login.label`),
                                rules: [
                                    {
                                        required: loginRequired,
                                        message: t(`${ns}.login.required`),
                                    },
                                    {
                                        min: 3,
                                        message: t(`${ns}.login.min`, {
                                            min: 3,
                                        }),
                                    },
                                    {
                                        max: 255,
                                        message: t(`${ns}.login.max`, {
                                            max: 255,
                                        }),
                                    },
                                    {
                                        pattern: /^[a-zA-Z0-9._%+\-@]{3,254}$/,
                                        message: t(`${ns}.login.pattern`),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<UserOutlined />}
                                        type="text"
                                        placeholder={t(
                                            `${ns}.login.placeholder`,
                                        )}
                                        disabled={credentialsDisabled}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 12,
                        items: [
                            {
                                field: 'password',
                                label: t(`${ns}.password.label`),
                                rules: [
                                    {
                                        required: passwordRequired,
                                        message: t(`${ns}.password.required`),
                                    },
                                    {
                                        min: 3,
                                        message: t(`${ns}.password.min`),
                                    },
                                ],
                                children: (
                                    <Input.Password
                                        prefix={<SignatureOutlined />}
                                        placeholder={t(
                                            `${ns}.password.placeholder`,
                                        )}
                                        disabled={passwordDisabled}
                                    />
                                ),
                            },
                        ],
                    },
                ],
            },
        ],
    };
};
