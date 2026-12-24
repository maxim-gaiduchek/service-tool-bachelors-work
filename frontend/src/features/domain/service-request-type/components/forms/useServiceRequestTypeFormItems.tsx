import { EditOutlined } from '@ant-design/icons';
import { Checkbox, Divider } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import {
    TranslationInputText,
    TranslationInputTextArea,
} from 'components/inputs';

interface UseServiceRequestTypeFormItemsProps {
    ns: string;
}

export const useServiceRequestTypeFormItems = <T,>({
    ns,
}: UseServiceRequestTypeFormItemsProps): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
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
                                field: 'emergencyFlag',
                                valuePropName: 'checked',
                                tooltip: {
                                    title: t(`${ns}.emergencyFlag.hint`),
                                },
                                children: (
                                    <Checkbox>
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
