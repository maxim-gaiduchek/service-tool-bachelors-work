import { StrictMode } from 'react';

import ServiceToolApp from 'app/ServiceToolApp';
import { createRoot } from 'react-dom/client';

import './index.scss';

createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <ServiceToolApp />
    </StrictMode>,
);
