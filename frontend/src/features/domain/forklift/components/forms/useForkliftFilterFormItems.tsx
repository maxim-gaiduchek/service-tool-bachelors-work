import {
    CalendarOutlined,
    GlobalOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { DatePicker, Input } from 'antd';
import dayjs from 'dayjs';
import { CompanySelect } from 'features/domain/company';
import { EquipmentTypeSelect } from 'features/domain/equipment-type';
import { ForkliftsSearchParams } from 'features/domain/forklift';
import { LocationTableSelect } from 'features/domain/location';
import { ManufacturerSelect } from 'features/domain/manufacturer';
import { RegionSelect } from 'features/domain/region';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import { NumberRangeInputFormItem } from 'components/inputs';

interface UseForkliftFilterFormItemsProps {
    ns: string;
}

export const useForkliftFilterFormItems = ({
    ns,
}: UseForkliftFilterFormItemsProps): FormProps<ForkliftsSearchParams>['formItemsProps'] => {
    const { t } = useTranslation();
    const { antdPickerLocale } = useLanguageConfig();
    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        section: 'general',
                        icon: <InfoCircleOutlined />,
                        span: 8,
                        items: [
                            {
                                field: 'serialNumber',
                                children: (
                                    <Input
                                        prefix={<NumberOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.serialNumber.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                field: 'model',
                                children: (
                                    <Input
                                        prefix={<TagOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.model.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                name: 'yearOfProductionRange',
                                field: 'yearOfProduction',
                                getValueProps: (value) => ({
                                    value: value
                                        ? [
                                              value[0]
                                                  ? dayjs(
                                                        String(value[0]),
                                                        'YYYY',
                                                    )
                                                  : null,
                                              value[1]
                                                  ? dayjs(
                                                        String(value[1]),
                                                        'YYYY',
                                                    )
                                                  : null,
                                          ]
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value
                                        ? [
                                              value[0]?.year
                                                  ? value[0].year()
                                                  : undefined,
                                              value[1]?.year
                                                  ? value[1].year()
                                                  : undefined,
                                          ]
                                        : undefined,
                                children: (
                                    <DatePicker.RangePicker
                                        picker="year"
                                        locale={antdPickerLocale}
                                        prefix={<CalendarOutlined />}
                                        placeholder={[
                                            t(
                                                `${ns}.fields.yearOfProduction.min.placeholder`,
                                            ),
                                            t(
                                                `${ns}.fields.yearOfProduction.max.placeholder`,
                                            ),
                                        ]}
                                        style={{
                                            width: '100%',
                                        }}
                                        allowClear
                                        allowEmpty
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'location',
                        icon: <GlobalOutlined />,
                        span: 8,
                        items: [
                            {
                                name: 'locationIds',
                                field: 'location',
                                children: (
                                    <LocationTableSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.location.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'regionIds',
                                field: 'regions',
                                children: (
                                    <RegionSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.regions.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'companyIds',
                                field: 'companies',
                                children: (
                                    <CompanySelect
                                        mode="multiple"
                                        placeholder={t(
                                            `${ns}.fields.companies.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'forklift',
                        icon: <TruckOutlined />,
                        span: 8,
                        items: [
                            {
                                type: 'regularItem',
                                children: (
                                    <NumberRangeInputFormItem
                                        label={t(
                                            `${ns}.fields.operatingHours.label`,
                                        )}
                                        minName="operatingHoursMin"
                                        maxName="operatingHoursMax"
                                        placeholderMin={t(
                                            `${ns}.fields.operatingHours.min.placeholder`,
                                        )}
                                        placeholderMax={t(
                                            `${ns}.fields.operatingHours.max.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'manufacturerIds',
                                field: 'manufacturer',
                                children: (
                                    <ManufacturerSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.manufacturer.placeholder`,
                                        )}
                                        unitTypes={['FORKLIFT']}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                name: 'equipmentTypeIds',
                                field: 'equipmentType',
                                children: (
                                    <EquipmentTypeSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.equipmentType.placeholder`,
                                        )}
                                        unitTypes={['FORKLIFT']}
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
