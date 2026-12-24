import { SignatureOutlined, UserOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { UserCredentialsDto } from 'features/auth';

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
