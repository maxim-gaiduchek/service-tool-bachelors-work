import {
    EditOutlined,
    EnvironmentOutlined,
    FormOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseCompanyFormItemsProps {
    ns: string;
}

export const useCompanyFormItems = <T,>({
    ns,
}: UseCompanyFormItemsProps): FormProps<T>['formItemsProps'] => {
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
                                field: 'name',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.name.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.name.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.name.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'address',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.address.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.address.validation.max`,
                                            {
                                                max: 1023,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EnvironmentOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.address.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={1023}
                                    />
                                ),
                            },
                            {
                                field: 'registrationNumber',
                                rules: [
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.registrationNumber.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<FormOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.registrationNumber.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'description',
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.description.validation.max`,
                                            {
                                                max: 1023,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input.TextArea
                                        rows={4}
                                        placeholder={t(
                                            `${ns}.fields.description.placeholder`,
                                        )}
                                        showCount
                                        maxLength={1023}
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
