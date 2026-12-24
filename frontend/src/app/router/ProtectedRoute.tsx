import React, { useState } from 'react';

import { useTranslation } from 'react-i18next';
import { Navigate, Outlet, useLocation } from 'react-router-dom';

import { LoadingLayout } from 'components/layout';
import { SecuredErrorPage } from 'pages/error';

import { useAuthentication, useUser } from 'features/auth';

import { buildUserProfilePath, Role } from 'features/domain/user';

import { PATHS } from './paths';

interface ProtectedRouteProps {
    allowedRoles?: Role[];
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({
    allowedRoles,
}) => {
    const { t } = useTranslation('routing', { keyPrefix: 'routing' });

    const { isInitLoading: isAuthInitLoading, authenticated } =
        useAuthentication();

    const {
        user,
        initLoading: isUserInitLoading,
        isError: isUserError,
    } = useUser();

    const [roleOnOpen] = useState(() => user?.currentRole);

    const location = useLocation();
    const redirect = `${location.pathname}${location.search}${location.hash}`;

    if (isAuthInitLoading) {
        return <LoadingLayout fullScreen />;
    }
    if (!authenticated) {
        return <Navigate to={PATHS.AUTH.LOGIN} state={{ redirect }} replace />;
    }
    if (isUserInitLoading) {
        return <LoadingLayout fullScreen />;
    }
    if (isUserError) {
        return (
            <SecuredErrorPage error="500" title={t('errors.userLoadFailed')} />
        );
    }
    if (!user) {
        return (
            <SecuredErrorPage error="500" title={t('errors.userLoadFailed')} />
        );
    }
    if (allowedRoles && !allowedRoles.includes(user.currentRole)) {
        if (roleOnOpen && roleOnOpen !== user.currentRole) {
            return (
                <Navigate
                    to={buildUserProfilePath(user.id, [user.currentRole])}
                    replace
                />
            );
        }
        return (
            <SecuredErrorPage error="404" title={t('errors.pageNotFound')} />
        );
    }
    return <Outlet />;
};
