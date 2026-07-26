import { EditOutlined } from '@ant-design/icons';
import { Input } from 'antd';
import { UnitType, UnitTypeSelect } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseManufacturerFormItemsProps {
    ns: string;
    defaultUnitType?: UnitType;
}

export const useManufacturerFormItems = <T,>({
    ns,
    defaultUnitType,
}: UseManufacturerFormItemsProps): FormProps<T>['formItemsProps'] => {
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
                                field: 'name',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.name.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.name.validation.max`,
                                            {
                                                max: 255,
                                            },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.name.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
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
