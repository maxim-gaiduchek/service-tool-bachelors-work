import React, { PropsWithChildren } from 'react';

import { Layout, theme } from 'antd';

import { joinClassNames } from 'utils/class-names';

import { useAppConfig } from 'features/app';

import styles from './MainLayoutContent.module.scss';

const { Content } = Layout;

export interface MainLayoutContentProps extends PropsWithChildren {
    imageBg?: boolean;
}

export const MainLayoutContent: React.FC<MainLayoutContentProps> = ({
    imageBg = false,
    children,
}) => {
    const { appTheme } = useAppConfig();
    const { token } = theme.useToken();
    return (
        <Content
            className={joinClassNames(
                styles.content,
                imageBg && styles.imageBg,
                imageBg && (appTheme === 'dark' ? styles.dark : styles.light),
            )}
            style={imageBg ? undefined : { background: token.colorBgContainer }}
        >
            {children}
        </Content>
    );
};
