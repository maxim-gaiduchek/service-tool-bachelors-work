import React from 'react';

import { App, type AppProps, theme } from 'antd';

const { useApp } = App;

const AppWrapper: React.FC<AppProps> = ({ children, ...props }) => {
    const {token} = theme.useToken();

    return (
        <App
            notification={{
                placement: 'bottomRight',
                stack: false,
            }}
            {...props}
            style={{
                backgroundColor: token.colorBgContainer,
                ...props.style,
            }}
        >
            {children}
        </App>
    );
};

export { AppWrapper as App, useApp };

export { type AppProps } from 'antd';
