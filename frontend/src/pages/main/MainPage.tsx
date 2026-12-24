import React from 'react';

import { Navigate } from 'react-router-dom';

import { useUser } from 'features/auth';

import { buildUserProfilePath } from 'features/domain/user';

export const MainPage: React.FC = () => {
    const { user } = useUser();
    return (
        <Navigate
            to={buildUserProfilePath(user!.id, [user!.currentRole])}
            replace
        />
    );
};
