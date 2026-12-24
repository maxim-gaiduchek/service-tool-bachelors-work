import { CalendarOutlined, NumberOutlined } from '@ant-design/icons';
import { DatePicker, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import dayjs from 'features/dates';
import { useLanguageConfig } from 'features/lang';

import { CompanySelect } from 'features/domain/company';
import { UnitOwnershipTypeSelect } from 'features/domain/contract';

interface UseContractFormItemsProps {
    ns: string;
}

export const useContractFormItems = <T,>({
    ns,
}: UseContractFormItemsProps): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
    const { antdPickerLocale } = useLanguageConfig();

    return {
        ns,
        rows: [
            {
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'contractNumber',
                                rules: [
                                    {
                                        required: true,
                                        whitespace: true,
                                        message: t(
                                            `${ns}.fields.contractNumber.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.contractNumber.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<NumberOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.contractNumber.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'company',
                                name: ['company', 'id'],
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
                                    />
                                ),
                            },
                            {
                                field: 'ownershipType',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.ownershipType.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <UnitOwnershipTypeSelect
                                        placeholder={t(
                                            `${ns}.fields.ownershipType.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'contractStartDate',
                                getValueProps: (value?: string) => ({
                                    value: value
                                        ? dayjs(value, 'YYYY-MM-DD')
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value
                                        ? value.format('YYYY-MM-DD')
                                        : undefined,
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.contractStartDate.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <DatePicker
                                        picker="date"
                                        locale={antdPickerLocale}
                                        prefix={<CalendarOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.contractStartDate.placeholder`,
                                        )}
                                        style={{ width: '100%' }}
                                    />
                                ),
                            },
                            {
                                field: 'contractEndDate',
                                getValueProps: (value?: string) => ({
                                    value: value
                                        ? dayjs(value, 'YYYY-MM-DD')
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value
                                        ? value.format('YYYY-MM-DD')
                                        : undefined,
                                children: (
                                    <DatePicker
                                        picker="date"
                                        locale={antdPickerLocale}
                                        prefix={<CalendarOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.contractEndDate.placeholder`,
                                        )}
                                        style={{ width: '100%' }}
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
