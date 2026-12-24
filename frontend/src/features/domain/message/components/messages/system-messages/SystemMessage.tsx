import React, { PropsWithChildren } from 'react';

import { Divider } from 'antd';

import styles from './SystemMessage.module.scss';

export interface SystemMessageProps extends PropsWithChildren {
    withDivider?: boolean;
}

export const SystemMessage: React.FC<SystemMessageProps> = ({
    children,
    withDivider = false,
}) => {
    const text = <span className={styles.text}>{children}</span>;
    return (
        <div className={styles.container}>
            {withDivider ? (
                <Divider className={styles.divider}>{text}</Divider>
            ) : (
                text
            )}
        </div>
    );
};
