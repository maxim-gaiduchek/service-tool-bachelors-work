import React from 'react';

import styles from './ErrorDeveloperDetails.module.scss';

interface ErrorDeveloperDetailsProps {
    code: string;
    description?: string;
}

export const ErrorDeveloperDetails: React.FC<ErrorDeveloperDetailsProps> = ({
    code,
    description,
}) => (
    <div className={styles.details}>
        <span className={styles.code}>{code}</span>
        {description && `: ${description}`}
    </div>
);
