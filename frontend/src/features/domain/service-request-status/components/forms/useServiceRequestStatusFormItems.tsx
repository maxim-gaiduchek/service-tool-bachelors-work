import { useEffect } from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Checkbox, Divider, FormInstance } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormProps } from 'components/forms';
import {
    TranslationInputText,
    TranslationInputTextArea,
} from 'components/inputs';

import {
    ServiceRequestStatusGroup,
    ServiceRequestStatusGroupSelect,
} from 'features/domain/service-request-status';

export interface ServiceRequestStatusExpectedDto {
    statusGroup: ServiceRequestStatusGroup;
    defaultFlag?: boolean;
    emergencyFlag?: boolean;
}

interface UseServiceRequestStatusFormItemsProps<T> {
    form: FormInstance<T>;
    ns: string;
}

export const useServiceRequestStatusFormItems = <
    T extends ServiceRequestStatusExpectedDto,
>({
    form,
    ns,
}: UseServiceRequestStatusFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();

    const statusGroup = Form.useWatch('statusGroup', form);

    useEffect(() => {
        if (statusGroup !== 'PENDING') {
            form.setFieldsValue({
                defaultFlag: false,
                emergencyFlag: false,
            } as Partial<T>);
        }
    }, [form, statusGroup]);

    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 12,
                        items: [
                            {
                                field: 'names',
                                label: false,
                                children: (
                                    <TranslationInputText
                                        name="names"
                                        ns={ns}
                                        fieldKey="names"
                                        label={t(`${ns}.fields.names.title`)}
                                        prefix={<EditOutlined />}
                                    />
                                ),
                            },
                            {
                                type: 'regularItem',
                                key: 'divider',
                                children: <Divider />,
                            },
                            {
                                field: 'statusGroup',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.name.statusGroup.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <ServiceRequestStatusGroupSelect
                                        placeholder={t(
                                            `${ns}.fields.statusGroup.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'defaultFlag',
                                valuePropName: 'checked',
                                tooltip: {
                                    title: t(`${ns}.defaultFlag.hint`),
                                },
                                children: (
                                    <Checkbox
                                        disabled={statusGroup !== 'PENDING'}
                                    >
                                        {t(`${ns}.defaultFlag.placeholder`)}
                                    </Checkbox>
                                ),
                            },
                            {
                                field: 'emergencyFlag',
                                valuePropName: 'checked',
                                tooltip: {
                                    title: t(`${ns}.defaultFlag.hint`),
                                },
                                children: (
                                    <Checkbox
                                        disabled={statusGroup !== 'PENDING'}
                                    >
                                        {t(`${ns}.emergencyFlag.placeholder`)}
                                    </Checkbox>
                                ),
                            },
                        ],
                    },
                    {
                        span: 12,
                        items: [
                            {
                                field: 'descriptions',
                                label: false,
                                children: (
                                    <TranslationInputTextArea
                                        name="descriptions"
                                        ns={ns}
                                        fieldKey="descriptions"
                                        label={t(
                                            `${ns}.fields.descriptions.title`,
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
