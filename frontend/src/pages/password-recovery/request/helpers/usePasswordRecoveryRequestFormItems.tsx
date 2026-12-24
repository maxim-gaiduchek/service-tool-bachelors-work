import { MailOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { PasswordRecoveryRequestDto } from 'features/domain/password-recovery';

interface UsePasswordRecoveryRequestFormItemsProps {
    ns: string;
}

export const usePasswordRecoveryRequestFormItems = ({
    ns,
}: UsePasswordRecoveryRequestFormItemsProps): FormProps<PasswordRecoveryRequestDto>['formItemsProps'] => {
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
                                field: 'email',
                                rules: [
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
                                        message: t(
                                            `${ns}.validation.email.max`,
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<MailOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.email.placeholder`,
                                        )}
                                        type="email"
                                        autoComplete="email"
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
