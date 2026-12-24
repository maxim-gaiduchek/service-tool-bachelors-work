import React from 'react';

import { UserOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { Sex, SEXES } from 'features/domain/user';

export const SexSelect: React.FC<SelectProps<Sex>> = (selectProps) => {
    const { t } = useTranslation('user', { keyPrefix: 'sex' });

    const sexSelectOptions = SEXES.map((sex) => ({
        value: sex,
        label: t(sex),
    }));

    return (
        <Select
            prefix={<UserOutlined />}
            options={sexSelectOptions}
            {...selectProps}
        />
    );
};
