import {
    CalendarOutlined,
    ClockCircleOutlined,
    HomeOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { DatePicker, Input, InputNumber } from 'antd';
import { PickerLocale } from 'antd/es/date-picker/generatePicker';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import dayjs from 'features/dates';

import { ContractTableSelect } from 'features/domain/contract';
import { EquipmentTypeSelect } from 'features/domain/equipment-type';
import { LocationTableSelect } from 'features/domain/location';
import {
    UnitManufacturerFormSelect,
    UnitModelFormSelect,
} from 'features/domain/model';

interface UseUnitFormItemsProps {
    ns: string;
    antdPickerLocale: PickerLocale;
}

export const useTruckFormItems = <T,>({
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
                                        allowClear={false}
                                    />
                                ),
                            },
                            {
                                field: 'contract',
                                name: 'contract',
                                children: (
                                    <ContractTableSelect
                                        placeholder={t(
                                            `${ns}.fields.contract.placeholder`,
                                        )}
                                        valueType="idDto"
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'truck',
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
                                    <UnitManufacturerFormSelect
                                        unitType="TRUCK"
                                        placeholder={t(
                                            `${ns}.fields.manufacturer.placeholder`,
                                        )}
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
                                ],
                                children: (
                                    <UnitModelFormSelect
                                        unitType="TRUCK"
                                        placeholder={t(
                                            `${ns}.fields.model.placeholder`,
                                        )}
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
                                        unitTypes={['TRUCK']}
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
