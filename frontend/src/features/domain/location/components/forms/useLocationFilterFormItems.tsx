import { EditOutlined, EnvironmentOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { CompanySelect } from 'features/domain/company';
import { LocationsSearchParams } from 'features/domain/location';
import { RegionSelect } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseLocationFilterFormItemsProps {
    ns: string;
}

export const useLocationFilterFormItems = ({
    ns,
}: UseLocationFilterFormItemsProps): FormProps<LocationsSearchParams>['formItemsProps'] => {
    const { t } = useTranslation();
    return {
        ns,
        rows: [
            {
                gutter: 24,
                withDividers: false,
                cols: [
                    {
                        span: 6,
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
                                        allowClear
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 6,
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
                                        allowClear
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 6,
                        items: [
                            {
                                name: 'regionIds',
                                field: 'regions',
                                children: (
                                    <RegionSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.regions.placeholder`,
                                        )}
                                        allowClear
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 6,
                        items: [
                            {
                                name: 'companyIds',
                                field: 'companies',
                                children: (
                                    <CompanySelect
                                        mode="multiple"
                                        placeholder={t(
                                            `${ns}.fields.companies.placeholder`,
                                        )}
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
