import React from 'react';

import { Card, Layout } from 'antd';
import { Outlet } from 'react-router-dom';

import { MainLayoutHeader } from './header';
import { MainLayoutNavbar } from './navbar';

const { Content } = Layout;

interface MainLayoutProps {
    showNavbar?: boolean;
}

export const MainLayout: React.FC<MainLayoutProps> = ({
    showNavbar = true,
}: MainLayoutProps) => (
    <Layout style={{ width: '100vw', height: '100vh', overflow: 'hidden' }}>
        <MainLayoutHeader />
        <Layout hasSider style={{ minWidth: 0, minHeight: 0 }}>
            {showNavbar && <MainLayoutNavbar />}
            <Content
                style={{
                    margin: 4,
                    padding: 0,
                    minWidth: 0,
                    minHeight: 0,
                    overflow: 'hidden',
                }}
            >
                <Card
                    style={{
                        width: '100%',
                        height: '100%',
                    }}
                    styles={{
                        body: {
                            width: '100%',
                            height: '100%',
                            display: 'flex',
                            minWidth: 0,
                            minHeight: 0,
                            overflowY: 'auto',
                            overflowX: 'hidden',
                            padding: 0,
                            margin: 0,
                        },
                    }}
                >
                    <Outlet />
                </Card>
            </Content>
        </Layout>
    </Layout>
);
