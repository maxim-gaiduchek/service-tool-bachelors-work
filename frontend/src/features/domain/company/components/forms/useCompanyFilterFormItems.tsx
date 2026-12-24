import {
    EditOutlined,
    EnvironmentOutlined,
    FormOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { CompaniesSearchParams } from 'features/domain/company';

interface UseCompanyFilterFormItemsProps {
    ns: string;
}

export const useCompanyFilterFormItems = ({
    ns,
}: UseCompanyFilterFormItemsProps): FormProps<CompaniesSearchParams>['formItemsProps'] => {
    const { t } = useTranslation();
    return {
        ns,
        rows: [
            {
                gutter: 24,
                withDividers: false,
                cols: [
                    {
                        span: 8,
                        items: [
                            {
                                field: 'name',
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        type="text"
                                        placeholder={t(
                                            `${ns}.fields.name.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 8,
                        items: [
                            {
                                field: 'address',
                                children: (
                                    <Input
                                        prefix={<EnvironmentOutlined />}
                                        type="text"
                                        placeholder={t(
                                            `${ns}.fields.address.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 8,
                        items: [
                            {
                                field: 'registrationNumber',
                                children: (
                                    <Input
                                        prefix={<FormOutlined />}
                                        type="text"
                                        placeholder={t(
                                            `${ns}.fields.registrationNumber.placeholder`,
                                        )}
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
