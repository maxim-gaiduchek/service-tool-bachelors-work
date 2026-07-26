import {
    AppstoreOutlined,
    CalendarOutlined,
    ClockCircleOutlined,
    FlagOutlined,
} from '@ant-design/icons';
import { DatePicker, FormInstance, Input, TimePicker } from 'antd';
import dayjs from 'dayjs';
import { IdDto } from 'features/common';
import { ForkliftTableSelect } from 'features/domain/forklift';
import { ForkliftComponentTableSelect } from 'features/domain/forklift-component';
import { ServiceRequestTypeSelect } from 'features/domain/service-request-type';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { Form, FormProps, NamePath } from 'components/forms';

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

    const ns = 'serviceRequest.modal.form';

    const preferredExecutionDateWatch = Form.useWatch(
        'preferredExecutionDate',
        form,
    );
    const forkliftWatch = Form.useWatch('forklift', form);
    const forkliftComponentWatch = Form.useWatch('forkliftComponent', form);

    const requireUnits = async () => {
        const { forklift, forkliftComponent } = form.getFieldsValue([
            'forklift',
            'forkliftComponent',
        ] as NamePath<T>[]);
        if (!forklift && !forkliftComponent) {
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
                                name: 'forklift',
                                field: 'forklifts',
                                dependencies: ['forkliftComponent'],
                                rules: [
                                    {
                                        validator: requireUnits,
                                    },
                                ],
                                children: (
                                    <ForkliftTableSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.forklifts.placeholder`,
                                        )}
                                        disabled={
                                            !!defaultUnits?.length ||
                                            !!forkliftComponentWatch
                                        }
                                    />
                                ),
                            },
                            {
                                name: 'forkliftComponent',
                                field: 'forkliftComponents',
                                dependencies: ['forklift'],
                                rules: [
                                    {
                                        validator: requireUnits,
                                    },
                                ],
                                children: (
                                    <ForkliftComponentTableSelect
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.forkliftComponents.placeholder`,
                                        )}
                                        disabled={
                                            !!defaultUnits?.length ||
                                            !!forkliftWatch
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
