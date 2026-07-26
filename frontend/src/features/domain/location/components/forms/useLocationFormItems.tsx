import { EditOutlined, EnvironmentOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { IdDto } from 'features/common';
import { CompanySelect } from 'features/domain/company';
import { RegionSelect } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseLocationFormItemsProps {
    ns: string;
    defaultRegion?: IdDto;
    defaultCompany?: IdDto;
}

export const useLocationFormItems = <T,>({
    ns,
    defaultRegion,
    defaultCompany,
}: UseLocationFormItemsProps): FormProps<T>['formItemsProps'] => {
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
                                name: ['region', 'id'],
                                field: 'region',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.region.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <RegionSelect
                                        placeholder={t(
                                            `${ns}.fields.region.placeholder`,
                                        )}
                                        value={defaultRegion?.id}
                                        disabled={!!defaultRegion}
                                    />
                                ),
                            },
                            {
                                name: ['company', 'id'],
                                field: 'company',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.company.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <CompanySelect
                                        placeholder={t(
                                            `${ns}.fields.company.placeholder`,
                                        )}
                                        value={defaultCompany?.id}
                                        disabled={!!defaultCompany}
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
