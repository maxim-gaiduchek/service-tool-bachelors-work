import React, { useEffect } from 'react';

import { useTranslation } from 'react-i18next';

interface DocumentTitle {
    path: (string | undefined)[];
}

export const DocumentTitle: React.FC<DocumentTitle> = ({ path }) => {
    const { t } = useTranslation('general');
    useEffect(() => {
        const fullPath = [...path, t('title')];
        document.title = fullPath.filter(Boolean).join(' | ');
    }, [path, t]);
    return null;
};
