import React, { useEffect, useRef } from 'react';

import { PATHS } from 'app/router';
import { Navigate } from 'react-router-dom';

import { LoadingLayout } from 'components/layout';

import { useAuthentication } from 'features/auth';

export const LogoutPage: React.FC = () => {
    const { authenticated, isInitLoading, logout } = useAuthentication();

    const logoutStartedRef = useRef(false);

    useEffect(() => {
        if (isInitLoading || !authenticated || logoutStartedRef.current) {
            return;
        }
        logoutStartedRef.current = true;
        logout().catch(() => undefined);
    }, [authenticated, isInitLoading, logout]);

    if (isInitLoading) {
        return <LoadingLayout fullScreen />;
    }
    if (!authenticated) {
        return <Navigate to={PATHS.AUTH.LOGIN} replace />;
    }
    return <LoadingLayout fullScreen />;
};
