import React from 'react';

import { Flex, Layout, SiderProps } from 'antd';

import { ScrollableFlex } from 'components/containers';
import { useScreenBreakpoints } from 'components/layout/hooks';

import {
    MainLayoutNavbarMenu,
    MainLayoutSiderUserProfileCard,
} from './components';

import styles from './MainLayoutNavbar.module.scss';

const { Sider } = Layout;

interface MainLayoutNavbarProps {
    navbarCollapsed?: boolean;
    setNavbarCollapsed?: SiderProps['onCollapse'];
}

export const MainLayoutNavbar: React.FC<MainLayoutNavbarProps> = ({
    navbarCollapsed = true,
    setNavbarCollapsed,
}) => {
    const { isMobile } = useScreenBreakpoints();

    const collapsed = isMobile && navbarCollapsed;

    return (
        <Sider
            className={styles.sider}
            width={isMobile ? 'min(85%, 360px)' : '20%'}
            collapsedWidth={0}
            collapsible={isMobile}
            collapsed={collapsed}
            onCollapse={setNavbarCollapsed}
            trigger={null}
        >
            <Flex vertical gap="large" className={styles.container}>
                <MainLayoutSiderUserProfileCard />
                <ScrollableFlex>
                    <MainLayoutNavbarMenu />
                </ScrollableFlex>
            </Flex>
        </Sider>
    );
};
