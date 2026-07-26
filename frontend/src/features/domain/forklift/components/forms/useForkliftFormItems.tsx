import {
    CalendarOutlined,
    ClockCircleOutlined,
    HomeOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { DatePicker, Input, InputNumber } from 'antd';
import { PickerLocale } from 'antd/es/date-picker/generatePicker';
import dayjs from 'dayjs';
import { EquipmentTypeSelect } from 'features/domain/equipment-type';
import { LocationTableSelect } from 'features/domain/location';
import { ManufacturerSelect } from 'features/domain/manufacturer';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseUnitFormItemsProps {
    ns: string;
    antdPickerLocale: PickerLocale;
}

export const useForkliftFormItems = <T,>({
    ns,
    antdPickerLocale,
}: UseUnitFormItemsProps): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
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
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.serialNumber.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.serialNumber.validation.max`,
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
                                            `${ns}.fields.serialNumber.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'model',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.model.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.model.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<TagOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.model.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'yearOfProduction',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.yearOfProduction.validation.required`,
                                        ),
                                    },
                                ],
                                getValueProps: (value?: number) => ({
                                    value: value
                                        ? dayjs(String(value), 'YYYY')
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value?.year ? value.year() : undefined,
                                children: (
                                    <DatePicker
                                        picker="year"
                                        locale={antdPickerLocale}
                                        prefix={<CalendarOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.yearOfProduction.placeholder`,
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
                    {
                        span: 8,
                        section: 'location',
                        icon: <HomeOutlined />,
                        items: [
                            {
                                field: 'location',
                                name: ['location', 'id'],
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.location.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <LocationTableSelect
                                        placeholder={t(
                                            `${ns}.fields.location.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            /* {
                                field: 'contract',
                                name: ['contract', 'id'],
                                children: (
                                    <ContractTableSelect
                                        placeholder={t(
                                            `${ns}.fields.contract.placeholder`,
                                        )}
                                    />
                                ),
                            }, */ // TODO
                        ],
                    },
                    {
                        section: 'forklift',
                        icon: <TruckOutlined />,
                        span: 8,
                        items: [
                            {
                                field: 'operatingHours',
                                children: (
                                    <InputNumber
                                        prefix={<ClockCircleOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.operatingHours.placeholder`,
                                        )}
                                        style={{ width: '100%' }}
                                        min={0}
                                    />
                                ),
                            },
                            {
                                field: 'manufacturer',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.manufacturer.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <ManufacturerSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.manufacturer.placeholder`,
                                        )}
                                        unitTypes={['FORKLIFT']}
                                    />
                                ),
                            },
                            {
                                field: 'equipmentType',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.equipmentType.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <EquipmentTypeSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.equipmentType.placeholder`,
                                        )}
                                        unitTypes={['FORKLIFT']}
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
