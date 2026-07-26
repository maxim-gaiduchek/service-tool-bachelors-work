import { SignatureOutlined, UserOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { UserCredentialsDto } from 'features/auth';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseLoginFormItemsProps {
    ns: string;
}

export const useLoginFormItems = ({
    ns,
}: UseLoginFormItemsProps): FormProps<UserCredentialsDto>['formItemsProps'] => {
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
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.validation.login.required`,
                                        ),
                                    },
                                    {
                                        min: 3,
                                        message: t(
                                            `${ns}.validation.login.min`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.validation.login.max`,
                                        ),
                                    },
                                    {
                                        pattern: /^[a-zA-Z0-9._%+\-@]{0,254}$/,
                                        message: t(
                                            `${ns}.validation.login.pattern`,
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<UserOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.login.placeholder`,
                                        )}
                                        type="text"
                                        autoComplete="email"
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
                                        min: 3,
                                        message: t(
                                            `${ns}.validation.password.min`,
                                        ),
                                    },
                                ],
                                children: (
                                    <Input.Password
                                        prefix={<SignatureOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.password.placeholder`,
                                        )}
                                        autoComplete="current-password"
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
