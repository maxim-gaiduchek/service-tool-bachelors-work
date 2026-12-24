import { EditOutlined } from '@ant-design/icons';
import { Divider } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import {
    TranslationInputText,
    TranslationInputTextArea,
} from 'components/inputs';

import { UnitType, UnitTypeSelect } from 'features/domain/unit';

interface UseEquipmentTypeFormItemsProps {
    ns: string;
    defaultUnitType?: UnitType;
}

export const useEquipmentTypeFormItems = <T,>({
    ns,
    defaultUnitType,
}: UseEquipmentTypeFormItemsProps): FormProps<T>['formItemsProps'] => {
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
                                field: 'unitType',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.unitType.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <UnitTypeSelect
                                        placeholder={t(
                                            `${ns}.fields.unitType.placeholder`,
                                        )}
                                        value={defaultUnitType}
                                        disabled={!!defaultUnitType}
                                    />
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
