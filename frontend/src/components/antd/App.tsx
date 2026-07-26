import React from 'react';

import { App, type AppProps } from 'antd';

const { useApp } = App;

const AppWrapper: React.FC<AppProps> = ({ children, ...props }) => (
    <App
        notification={{
            placement: 'bottomRight',
            stack: false,
        }}
        {...props}
    >
        {children}
    </App>
);

export { AppWrapper as App, useApp };

export { type AppProps } from 'antd';
