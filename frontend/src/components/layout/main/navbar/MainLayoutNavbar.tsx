import React from 'react';

import { Card, Flex, Layout } from 'antd';

import { ScrollableFlex } from 'components/containers';

import { MainLayoutNavbarMenu } from './components/MainLayoutNavbarMenu';
import { MainLayoutSiderUserProfileCard } from './components/MainLayoutSiderUserProfileCard';

const { Sider } = Layout;

export const MainLayoutNavbar: React.FC = () => (
    <Sider
        width="20%"
        style={{
            margin: 4,
            padding: 0,
            backgroundColor: 'inherit',
        }}
    >
        <Card
            style={{ width: '100%', height: '100%' }}
            styles={{
                body: {
                    width: '100%',
                    height: '100%',
                },
            }}
        >
            <Flex
                vertical
                gap="large"
                style={{ width: '100%', height: '100%' }}
            >
                <MainLayoutSiderUserProfileCard />
                <ScrollableFlex>
                    <MainLayoutNavbarMenu />
                </ScrollableFlex>
            </Flex>
        </Card>
    </Sider>
);
