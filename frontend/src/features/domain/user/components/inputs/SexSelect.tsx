import React from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { Sex, SEXES } from 'features/domain/user';
import { useTranslation } from 'react-i18next';

export const SexSelect: React.FC<SelectProps<Sex>> = (selectProps) => {
    const { t } = useTranslation();

    const sexSelectOptions = SEXES.map((sex) => ({
        value: sex,
        label: t(`sex.${sex}`),
    }));

    return (
        <Select
            prefix={<UserOutlined />}
            options={sexSelectOptions}
            {...selectProps}
        />
    );
};
