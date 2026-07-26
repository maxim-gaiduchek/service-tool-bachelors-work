import React from 'react';

import { useAuthentication, useUser } from 'features/auth';
import { Role } from 'features/domain/user';
import { useTranslation } from 'react-i18next';
import { Navigate, Outlet, useLocation } from 'react-router-dom';

import { LoadingLayout } from 'components/layout';
import { SecuredErrorPage } from 'pages';

import { PATHS } from './paths';

interface ProtectedRouteProps {
    allowedRoles?: Role[];
}

export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({
    allowedRoles,
}) => {
    const { t } = useTranslation();
    const ns = 'routing';

    const { isInitLoading: isAuthInitLoading, authenticated } =
        useAuthentication();

    const {
        user,
        initLoading: isUserInitLoading,
        isError: isUserError,
    } = useUser();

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
            <SecuredErrorPage
                fullScreen
                error="500"
                title={t(`${ns}.errors.userLoadFailed`)}
            />
        );
    }
    if (!user) {
        return (
            <SecuredErrorPage
                fullScreen
                error="500"
                title={t(`${ns}.errors.userLoadFailed`)}
            />
        );
    }
    if (allowedRoles && !allowedRoles.includes(user.currentRole)) {
        return (
            <SecuredErrorPage
                fullScreen
                error="404"
                title={t(`${ns}.errors.pageNotFound`)}
            />
        );
    }
    return <Outlet />;
};
