import React from 'react';

import { PATHS } from 'app/router';
import { Navigate } from 'react-router-dom';

export const UnitsPage: React.FC = () => (
    <Navigate to={PATHS.TRUCKS.ROOT} replace />
);
