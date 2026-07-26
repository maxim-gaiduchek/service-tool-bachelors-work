import { PATHS } from 'app/router';
import { useUser } from 'features/auth';
import { useUserQuery, WORKER_ROLES } from 'features/domain/user';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import React from 'react';

export const UserPage: React.FC = () => {
    const params = useParams<{ userId?: string }>();
    const userId = params.userId ? Number(params.userId) : undefined;
    const { user } = useUser();
    const { currentRole, id } = user!;

    const {
        data: otherUser,
        isLoading,
        isError,
        failureReason,
    } = useUserQuery(userId);

    const { t } = useTranslation();
    const ns = 'user.page.detail';

    if (userId !== id) {
        return <Navigate to={PATHS.USERS.DETAIL(id)} />;
    }

    const self = id === userId;
    if (self && currentRole === 'ROLE_COMPANY_CONTACT_PERSON') {
        return <Navigate to={PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(id)} />;
    }
    if (self && WORKER_ROLES.includes(currentRole)) {
        return <Navigate to={PATHS.SERVICE.WORKERS.DETAIL(id)} />;
    }

    if (isLoading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!otherUser || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }

    if (otherUser.roles.includes('ROLE_COMPANY_CONTACT_PERSON')) {
        return (
            <Navigate
                to={PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(otherUser.id)}
            />
        );
    }
    if (WORKER_ROLES.some((role) => otherUser.roles.includes(role))) {
        return <Navigate to={PATHS.SERVICE.WORKERS.DETAIL(id)} />;
    }

    return <Navigate to={PATHS.AUTH.LOGOUT} replace />;
};
