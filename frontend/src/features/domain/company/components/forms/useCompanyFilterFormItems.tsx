import { EditOutlined, EnvironmentOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { CompaniesSearchParams } from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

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
                        span: 12,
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
                        span: 12,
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
                ],
            },
        ],
    };
};
