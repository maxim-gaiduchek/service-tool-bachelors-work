import React from 'react';

import { Card, Image, Layout, Space } from 'antd';
import { Link } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';

import { ThemeSwitch, useAppConfig } from 'features/app';
import { LanguageSelector } from 'features/lang';

const { Header } = Layout;

export const MainLayoutHeader: React.FC = () => {
    const { appTheme } = useAppConfig();
    return (
        <Header
            style={{
                margin: 4,
                padding: 0,
                height: 90,
                background: 'transparent',
            }}
        >
            <Card
                style={{ height: '100%' }}
                styles={{
                    body: {
                        padding: '0 32px',
                        height: '100%',
                    },
                }}
            >
                <StretchedFlex
                    byWidth
                    byHeight
                    align="center"
                    justify="space-between"
                >
                    <Link to="/" style={{ display: 'inline-block' }}>
                        <Image
                            src={`/assets/banner-${appTheme}.svg`}
                            preview={false}
                            height={72}
                            style={{ width: 'auto' }}
                        />
                    </Link>
                    <Space size="middle">
                        <ThemeSwitch />
                        <LanguageSelector />
                    </Space>
                </StretchedFlex>
            </Card>
        </Header>
    );
};
