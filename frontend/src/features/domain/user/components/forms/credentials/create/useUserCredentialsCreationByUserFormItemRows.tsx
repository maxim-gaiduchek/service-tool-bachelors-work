import { useEffect } from 'react';

import { UserOutlined } from '@ant-design/icons';
import { FormInstance, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormItemsProps, NamePath } from 'components/forms';
import { LOGIN_REGEX } from 'utils/patterns';

interface UseUserCredentialsCreationByUserFormItemRowsProps<T> {
    form?: FormInstance<T>;
}

export const useUserCredentialsCreationByUserFormItemRows = <T,>({
    form,
}: UseUserCredentialsCreationByUserFormItemRowsProps<T>): FormItemsProps['rows'] => {
    const emailNamePath = 'email' as NamePath<T>;
    const loginNamePath = ['credentials', 'login'] as NamePath<T>;

    const email = Form.useWatch(emailNamePath, form);
    const login = Form.useWatch(loginNamePath, form);

    const { t } = useTranslation('user', {
        keyPrefix: 'modal.credentials.create.byUser.form',
    });

    useEffect(() => {
        if (!form || login || !email) {
            return;
        }
        form.setFieldValue(loginNamePath, email);
    }, [email, form, login]);

    return [
        {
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
                                    type="text"
                                    placeholder={t('fields.login.placeholder')}
                                />
                            ),
                        },
                    ],
                },
            ],
        },
    ];
};
