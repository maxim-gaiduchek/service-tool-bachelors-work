import { EditOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { ManufacturerSelect } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

interface UseModelFormItemsProps {
    ns: string;
    unitType?: UnitType;
    manufacturerDisabled?: boolean;
}

export const useModelFormItems = <T,>({
    ns,
    unitType,
    manufacturerDisabled,
}: UseModelFormItemsProps): FormProps<T>['formItemsProps'] => {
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
                                        unitTypes={
                                            unitType ? [unitType] : undefined
                                        }
                                        disabled={manufacturerDisabled}
                                    />
                                ),
                            },
                            {
                                field: 'name',
                                rules: [
                                    {
                                        required: true,
                                        whitespace: true,
                                        message: t(
                                            `${ns}.fields.name.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.name.validation.max`,
                                            { max: 255 },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.name.placeholder`,
                                        )}
                                        showCount
                                        maxLength={255}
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
                                            { max: 1023 },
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
