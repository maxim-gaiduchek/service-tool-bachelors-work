import React from 'react';

import { TeamOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { UNIT_OWNERSHIP_TYPES } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

export const UnitOwnershipTypeSelect: React.FC<SelectProps> = (props) => {
    const { t } = useTranslation("contract");

    const options = UNIT_OWNERSHIP_TYPES.map((type) => ({
        value: type,
        label: t(`unitOwnershipType.${type}`),
    }));

    return <Select prefix={<TeamOutlined />} options={options} {...props} />;
};
