import React from 'react';

import { useUser } from 'features/auth';
import { Navigate } from 'react-router-dom';

export const MainPage: React.FC = () => {
    const { user } = useUser();
    return <Navigate to={`/users/${user!.id}`} />;
};
