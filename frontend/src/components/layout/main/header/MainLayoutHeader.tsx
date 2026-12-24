import React, { Dispatch, SetStateAction } from 'react';

import { MenuOutlined } from '@ant-design/icons';
import { Button, Image, Layout } from 'antd';
import { PATHS } from 'app/router/paths';
import { Link, useLocation } from 'react-router-dom';

import { useScreenBreakpoints } from 'components/layout';

import { useAppConfig } from 'features/app';
import { useUser } from 'features/auth';

import { buildUserProfilePath } from 'features/domain/user';

import { MainLayoutHeaderSettings } from './MainLayoutHeaderSettings';

import styles from './MainLayoutHeader.module.scss';

const { Header } = Layout;

interface MainLayoutHeaderProps {
    setNavbarCollapsed?: Dispatch<SetStateAction<boolean>>;
}

export const MainLayoutHeader: React.FC<MainLayoutHeaderProps> = ({
    setNavbarCollapsed,
}) => {
    const { isMobile } = useScreenBreakpoints();
    const { appTheme } = useAppConfig();
    const { user } = useUser();
    const { pathname } = useLocation();

    const homePath = user
        ? buildUserProfilePath(user.id, [user.currentRole])
        : PATHS.AUTH.LOGIN;

    const onMenuButtonClick = () => {
        setNavbarCollapsed?.((prev) => !prev);
    };

    return (
        <Header className={styles.header}>
            <div className={styles.container}>
                {isMobile && (
                    <div className={styles.start}>
                        {setNavbarCollapsed && (
                            <Button
                                icon={<MenuOutlined />}
                                className={styles.iconButton}
                                onClick={onMenuButtonClick}
                            />
                        )}
                    </div>
                )}

                <Link
                    to={homePath}
                    replace={pathname === homePath}
                    className={styles.logoLink}
                >
                    <Image
                        src={`/assets/banner-${appTheme}.svg`}
                        preview={false}
                        height={isMobile ? 48 : 72}
                        className={styles.logo}
                    />
                </Link>

                <div className={styles.end}>
                    <MainLayoutHeaderSettings className={styles.iconButton} />
                </div>
            </div>
        </Header>
    );
};
