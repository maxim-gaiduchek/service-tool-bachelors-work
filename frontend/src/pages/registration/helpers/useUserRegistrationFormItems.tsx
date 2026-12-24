import { SignatureOutlined, UserOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import { PASSWORD_MIN_LENGTH } from 'utils/patterns';

import { UserRegistrationDto } from 'features/domain/registration';

interface UseUserRegistrationFormItemsProps {
    ns: string;
}

export const useUserRegistrationFormItems = ({
    ns,
}: UseUserRegistrationFormItemsProps): FormProps<UserRegistrationDto>['formItemsProps'] => {
    const { t } = useTranslation();
    return {
        ns,
        rows: [
            {
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'login',
                                children: (
                                    <Input
                                        prefix={<UserOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.login.placeholder`,
                                        )}
                                        disabled
                                    />
                                ),
                            },
                            {
                                field: 'password',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.password.required`,
                                        ),
                                    },
                                    {
                                        min: PASSWORD_MIN_LENGTH,
                                        message: t(
                                            `${ns}.validation.password.min`,
                                            { min: PASSWORD_MIN_LENGTH },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input.Password
                                        prefix={<SignatureOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.password.placeholder`,
                                        )}
                                        autoComplete="new-password"
                                    />
                                ),
                            },
                            {
                                field: 'passwordConfirmation',
                                dependencies: ['password'],
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.passwordConfirmation.required`,
                                        ),
                                    },
                                    ({ getFieldValue }) => ({
                                        validator(_, value) {
                                            if (
                                                !value ||
                                                getFieldValue('password') ===
                                                    value
                                            ) {
                                                return Promise.resolve();
                                            }
                                            return Promise.reject(
                                                new Error(
                                                    t(
                                                        `${ns}.validation.passwordConfirmation.match`,
                                                    ),
                                                ),
                                            );
                                        },
                                    }),
                                ],
                                children: (
                                    <Input.Password
                                        prefix={<SignatureOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.passwordConfirmation.placeholder`,
                                        )}
                                        autoComplete="new-password"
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
