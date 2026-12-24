import React from 'react';

import { Typography } from 'antd';

import styles from './HistoryTextValue.module.scss';

interface HistoryTextValueProps {
    value: string;
    old?: boolean;
}

export const HistoryTextValue: React.FC<HistoryTextValueProps> = ({
    value,
    old = false,
}) => (
    <Typography.Paragraph
        className={styles.text}
        type={old ? 'secondary' : undefined}
        ellipsis={{ rows: 3, expandable: 'collapsible' }}
    >
        {value}
    </Typography.Paragraph>
);
