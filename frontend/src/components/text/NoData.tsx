import React from 'react';

import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { useTranslation } from 'react-i18next';

export const NoData: React.FC<TextProps> = (props) => {
    const { t } = useTranslation("general");
    return (
        <Typography.Text type="secondary" {...props}>
            {t('text.noData')}
        </Typography.Text>
    );
};
