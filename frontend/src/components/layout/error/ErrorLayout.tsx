import React from 'react';

import { Result } from 'antd';

import { CenteredLayout, CenteredLayoutProps } from 'components/layout';

interface ErrorResultProps {
    error?: string | number;
    title?: string;
}
export type ErrorLayoutProps = ErrorResultProps & CenteredLayoutProps;

export const ErrorLayout: React.FC<ErrorLayoutProps> = ({
    error,
    title,
    fullScreen,
}) => {
    const code = error ? Number(error) : undefined;
    const style = {
        fontWeight: 'bold',
    };
    if (code === 403) {
        return (
            <CenteredLayout fullScreen={fullScreen}>
                <Result status="403" title={title} style={style} />
            </CenteredLayout>
        );
    }
    if (code === 404) {
        return (
            <CenteredLayout fullScreen={fullScreen}>
                <Result status="404" title={title} style={style} />
            </CenteredLayout>
        );
    }
    return (
        <CenteredLayout fullScreen={fullScreen}>
            <Result status="500" title={title} style={style} />
        </CenteredLayout>
    );
};
