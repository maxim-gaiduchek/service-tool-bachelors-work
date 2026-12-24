import React from 'react';

import { Result, ResultProps } from 'antd';

import { CenteredLayout, CenteredLayoutProps } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import styles from './ErrorLayout.module.scss';

interface ErrorResultProps {
    error?: string | number;
    title?: string;
}
export type ErrorLayoutProps = ErrorResultProps & CenteredLayoutProps;

const toResultStatus = (code: number | undefined): ResultProps['status'] => {
    if (code === 403) {
        return '403';
    }
    if (code === 404) {
        return '404';
    }
    return '500';
};

export const ErrorLayout: React.FC<ErrorLayoutProps> = ({
    error,
    title,
    fullScreen,
}) => {
    const status = toResultStatus(error ? Number(error) : undefined);

    return (
        <CenteredLayout fullScreen={fullScreen}>
            <DocumentTitle path={[title ?? status?.toString()]} />
            <Result status={status} title={title} className={styles.result} />
        </CenteredLayout>
    );
};
