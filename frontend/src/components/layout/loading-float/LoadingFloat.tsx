import React from 'react';

import { Spin } from 'antd';

import { joinClassNames } from 'utils/class-names';

import styles from './LoadingFloat.module.scss';

interface LoadingFloatProps {
    visible: boolean;
}

export const LoadingFloat: React.FC<LoadingFloatProps> = ({ visible }) => (
    <div
        className={joinClassNames(styles.container, !visible && styles.hidden)}
        aria-hidden={!visible}
    >
        <Spin size="small" />
    </div>
);
