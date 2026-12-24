import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';

import { useUser } from 'features/auth';

import { buildUserProfilePath, useUserQuery } from 'features/domain/user';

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

    const { t } = useTranslation('user', { keyPrefix: 'page.detail' });

    if (userId === undefined || userId === id) {
        const selfPath = buildUserProfilePath(id, [currentRole]);
        return (
            <Navigate
                to={
                    selfPath === PATHS.USERS.DETAIL(id)
                        ? PATHS.AUTH.LOGOUT
                        : selfPath
                }
                replace
            />
        );
    }

    if (isLoading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!otherUser || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }

    const otherUserPath = buildUserProfilePath(otherUser.id, otherUser.roles);
    if (otherUserPath === PATHS.USERS.DETAIL(otherUser.id)) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    return <Navigate to={otherUserPath} replace />;
};
