import React, { Suspense, useState } from 'react';

import { Layout } from 'antd';
import { Outlet, useLocation } from 'react-router-dom';

import { PageErrorBoundary } from 'components/layout/error';
import { useScreenBreakpoints } from 'components/layout/hooks';
import { LoadingLayout } from 'components/layout/loading';

import { useWebsocketErrorsSubscription } from 'features/websocket';

import { useChatsCacheSync } from 'features/domain/chat';

import { MainLayoutContent } from './content';
import { MainLayoutHeader } from './header';
import { MainLayoutNavbar } from './navbar';

import styles from './MainLayout.module.scss';

interface MainLayoutProps {
    showNavbar?: boolean;
    imageBg?: boolean;
}

export const MainLayout: React.FC<MainLayoutProps> = ({
    showNavbar = true,
    imageBg = false,
}: MainLayoutProps) => {
    const [navbarCollapsed, setNavbarCollapsed] = useState(true);
    const { isMobile } = useScreenBreakpoints();
    const { pathname } = useLocation();
    useWebsocketErrorsSubscription();
    useChatsCacheSync();

    const [navbarPathname, setNavbarPathname] = useState(pathname);
    if (navbarPathname !== pathname) {
        setNavbarPathname(pathname);
        setNavbarCollapsed(true);
    }

    return (
        <Layout className={styles.layout}>
            <MainLayoutHeader
                setNavbarCollapsed={showNavbar ? setNavbarCollapsed : undefined}
            />
            <Layout hasSider={showNavbar} className={styles.contentLayout}>
                {showNavbar && (
                    <MainLayoutNavbar
                        navbarCollapsed={navbarCollapsed}
                        setNavbarCollapsed={setNavbarCollapsed}
                    />
                )}
                {showNavbar && isMobile && !navbarCollapsed && (
                    <div
                        className={styles.navbarMask}
                        aria-hidden
                        onClick={() => setNavbarCollapsed(true)}
                    />
                )}
                <MainLayoutContent imageBg={imageBg}>
                    <PageErrorBoundary resetKey={pathname}>
                        <Suspense fallback={<LoadingLayout />}>
                            <Outlet />
                        </Suspense>
                    </PageErrorBoundary>
                </MainLayoutContent>
            </Layout>
        </Layout>
    );
};
