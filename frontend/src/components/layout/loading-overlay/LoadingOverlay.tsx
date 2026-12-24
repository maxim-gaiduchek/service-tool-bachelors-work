import React from 'react';

import { Spin } from 'antd';

import styles from './LoadingOverlay.module.scss';

interface LoadingOverlayProps {
    loading?: boolean;
}

export const LoadingOverlay: React.FC<LoadingOverlayProps> = ({
    loading = false,
}) => {
    if (!loading) {
        return null;
    }
    return (
        <div className={styles.overlay}>
            <Spin />
        </div>
    );
};
