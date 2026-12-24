import {
    ContactsOutlined,
    EditOutlined,
    InfoCircleOutlined,
    MailOutlined,
    PhoneOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormItemsProps } from 'components/forms';
import { PHONE_PATTERN } from 'utils/patterns';

const NAME_MAX_LENGTH = 255;
const CONTACT_MAX_LENGTH = 1023;

export interface UseUserSettingsFormItemsProps {
    ns: string;
}

export const useUserSettingsFormItems = ({
    ns,
}: UseUserSettingsFormItemsProps): FormItemsProps => {
    const { t } = useTranslation();

    const nameItem = (field: string, required: boolean) => ({
        field,
        rules: [
            ...(required
                ? [
                      {
                          required: true,
                          message: t(
                              `${ns}.fields.${field}.validation.required`,
                          ),
                      },
                  ]
                : []),
            {
                max: NAME_MAX_LENGTH,
                message: t(`${ns}.fields.${field}.validation.max`, {
                    max: NAME_MAX_LENGTH,
                }),
            },
        ],
        children: (
            <Input
                prefix={<EditOutlined />}
                placeholder={t(`${ns}.fields.${field}.placeholder`)}
                showCount
                maxLength={NAME_MAX_LENGTH}
                allowClear
            />
        ),
    });

    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 12,
                        section: 'general',
                        icon: <InfoCircleOutlined />,
                        items: [
                            nameItem('firstName', true),
                            nameItem('lastName', true),
                            nameItem('middleName', false),
                        ],
                    },
                    {
                        span: 12,
                        section: 'contacts',
                        icon: <ContactsOutlined />,
                        items: [
                            {
                                field: 'phone',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.phone.validation.required`,
                                        ),
                                    },
                                    {
                                        max: CONTACT_MAX_LENGTH,
                                        message: t(
                                            `${ns}.fields.phone.validation.max`,
                                            { max: CONTACT_MAX_LENGTH },
                                        ),
                                    },
                                    {
                                        pattern: PHONE_PATTERN,
                                        message: t(
                                            `${ns}.fields.phone.validation.pattern`,
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<PhoneOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.phone.placeholder`,
                                        )}
                                        showCount
                                        maxLength={CONTACT_MAX_LENGTH}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                field: 'email',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.email.validation.required`,
                                        ),
                                    },
                                    {
                                        type: 'email',
                                        message: t(
                                            `${ns}.fields.email.validation.pattern`,
                                        ),
                                    },
                                    {
                                        max: CONTACT_MAX_LENGTH,
                                        message: t(
                                            `${ns}.fields.email.validation.max`,
                                            { max: CONTACT_MAX_LENGTH },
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
                                        showCount
                                        maxLength={CONTACT_MAX_LENGTH}
                                        allowClear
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
