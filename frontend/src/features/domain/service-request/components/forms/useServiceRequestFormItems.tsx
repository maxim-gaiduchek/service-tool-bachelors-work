import {
    AppstoreOutlined,
    CalendarOutlined,
    ClockCircleOutlined,
    FlagOutlined,
} from '@ant-design/icons';
import { DatePicker, FormInstance, Input, TimePicker } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormProps, NamePath } from 'components/forms';

import { IdDto } from 'features/common';
import dayjs from 'features/dates';
import { useLanguageConfig } from 'features/lang';

import { AttachmentTableSelect } from 'features/domain/attachment';
import { ServiceRequestTypeSelect } from 'features/domain/service-request-type';
import { TruckTableSelect } from 'features/domain/truck';

interface UseServiceRequestFormItemsProps<T> {
    form: FormInstance<T>;
    defaultUnits?: IdDto[];
}

export const useServiceRequestFormItems = <T,>({
    form,
    defaultUnits,
}: UseServiceRequestFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
    const { antdPickerLocale } = useLanguageConfig();

    const ns = 'serviceRequest:modal.form';

    const preferredExecutionDateWatch = Form.useWatch<unknown>(
        'preferredExecutionDate',
        form,
    );
    const truckWatch = Form.useWatch<unknown>('truck', form);
    const attachmentWatch = Form.useWatch<unknown>('attachment', form);

    const requireUnits = async () => {
        const { truck, attachment } = form.getFieldsValue([
            'truck',
            'attachment',
        ] as NamePath<T>[]);
        if (!truck && !attachment) {
            throw new Error(t(`${ns}.fields.units.validation.required`));
        }
    };

    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        section: 'issue',
                        icon: <FlagOutlined />,
                        span: 8,
                        items: [
                            {
                                field: 'requestType',
                                name: ['requestType', 'id'],
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.requestType.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <ServiceRequestTypeSelect
                                        placeholder={t(
                                            `${ns}.fields.requestType.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'issueDescription',
                                rules: [
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.issueDescription.validation.max`,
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
                                            `${ns}.fields.issueDescription.placeholder`,
                                        )}
                                        showCount
                                        maxLength={1023}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'unit',
                        icon: <AppstoreOutlined />,
                        span: 8,
                        items: [
                            {
                                name: 'truck',
                                field: 'trucks',
                                dependencies: ['attachment'],
                                rules: [
                                    {
                                        validator: requireUnits,
                                    },
                                ],
                                children: (
                                    <TruckTableSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.trucks.placeholder`,
                                        )}
                                        disabled={
                                            !!defaultUnits?.length ||
                                            !!attachmentWatch
                                        }
                                    />
                                ),
                            },
                            {
                                name: 'attachment',
                                field: 'attachments',
                                dependencies: ['truck'],
                                rules: [
                                    {
                                        validator: requireUnits,
                                    },
                                ],
                                children: (
                                    <AttachmentTableSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.attachments.placeholder`,
                                        )}
                                        disabled={
                                            !!defaultUnits?.length ||
                                            !!truckWatch
                                        }
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        section: 'preferredExecutionDateTime',
                        icon: <ClockCircleOutlined />,
                        span: 8,
                        items: [
                            {
                                field: 'preferredExecutionDate',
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
                                            `${ns}.fields.preferredExecutionDate.placeholder`,
                                        )}
                                        style={{ width: '100%' }}
                                    />
                                ),
                            },
                            {
                                field: 'preferredExecutionTime',
                                getValueProps: (value?: string) => ({
                                    value: value
                                        ? dayjs(value, 'HH:mm')
                                        : undefined,
                                }),
                                normalize: (value) =>
                                    value ? value.format('HH:mm') : undefined,
                                children: (
                                    <TimePicker
                                        locale={antdPickerLocale}
                                        format="HH:mm"
                                        showSecond={false}
                                        prefix={<ClockCircleOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.preferredExecutionTime.placeholder`,
                                        )}
                                        style={{ width: '100%' }}
                                        disabled={!preferredExecutionDateWatch}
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
