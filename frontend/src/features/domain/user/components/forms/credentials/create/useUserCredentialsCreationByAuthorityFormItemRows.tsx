import { useEffect } from 'react';

import {
    SignatureOutlined,
    ThunderboltOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Checkbox, FormInstance, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormItemsProps, NamePath } from 'components/forms';
import { EntityBadge } from 'components/text';
import { LOGIN_REGEX, PASSWORD_MIN_LENGTH } from 'utils/patterns';

import { UserDtoWithCredentials } from 'features/domain/user';

interface UseUserCredentialsCreationByAuthorityFormItemRowsProps<T> {
    form?: FormInstance<T>;
}

export const useUserCredentialsCreationByAuthorityFormItemRows = <
    T extends UserDtoWithCredentials,
>({
    form,
}: UseUserCredentialsCreationByAuthorityFormItemRowsProps<T>): FormItemsProps['rows'] => {
    const emailNamePath = 'email' as NamePath<T>;
    const loginNamePath = ['credentials', 'login'] as NamePath<T>;
    const generatePasswordNamePath = [
        'credentials',
        'generatePassword',
    ] as NamePath<T>;
    const passwordNamePath = ['credentials', 'password'] as NamePath<T>;

    const generatePassword = Form.useWatch(generatePasswordNamePath, form);
    const email = Form.useWatch(emailNamePath, form);
    const login = Form.useWatch(loginNamePath, form);

    const { t } = useTranslation('user', {
        keyPrefix: 'modal.credentials.create.byAuthority.form',
    });

    const passwordDisabled = !!generatePassword;
    const passwordRequired = !generatePassword;

    useEffect(() => {
        if (!form) {
            return;
        }
        if (generatePassword) {
            form.setFieldValue(passwordNamePath, undefined);
        }
    }, [form, generatePassword]);

    useEffect(() => {
        if (!form) {
            return;
        }
        if (!login && email) {
            form.setFieldValue(loginNamePath, email);
        }
    }, [email, form, login]);

    return [
        {
            cols: [
                {
                    span: 24,
                    items: [
                        {
                            field: 'generatePassword',
                            name: generatePasswordNamePath,
                            label: false,
                            valuePropName: 'checked',
                            children: (
                                <Checkbox>
                                    <EntityBadge icon={<ThunderboltOutlined />}>
                                        {t('fields.generatePassword.label')}
                                    </EntityBadge>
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
                            name: loginNamePath,
                            label: t('fields.login.label'),
                            rules: [
                                {
                                    required: true,
                                    message: t('validation.login.required'),
                                },
                                {
                                    min: 3,
                                    message: t('validation.login.min', {
                                        min: 3,
                                    }),
                                },
                                {
                                    max: 255,
                                    message: t('validation.login.max', {
                                        max: 255,
                                    }),
                                },
                                {
                                    pattern: LOGIN_REGEX,
                                    message: t('validation.login.pattern'),
                                },
                            ],
                            children: (
                                <Input
                                    prefix={<UserOutlined />}
                                    placeholder={t('fields.login.placeholder')}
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
                            name: passwordNamePath,
                            label: t('fields.password.label'),
                            rules: [
                                {
                                    required: passwordRequired,
                                    message: t('validation.password.required'),
                                },
                                {
                                    min: PASSWORD_MIN_LENGTH,
                                    message: t('validation.password.min', {
                                        min: PASSWORD_MIN_LENGTH,
                                    }),
                                },
                            ],
                            children: (
                                <Input.Password
                                    prefix={<SignatureOutlined />}
                                    placeholder={t(
                                        'fields.password.placeholder',
                                    )}
                                    disabled={passwordDisabled}
                                />
                            ),
                        },
                    ],
                },
            ],
        },
    ];
};
