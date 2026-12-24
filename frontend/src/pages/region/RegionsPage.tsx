import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { RegionsTable } from 'features/domain/region';

import { RegionsPageHeader } from './headers';

export const RegionsPage = () => {
    const { t } = useTranslation('region', { keyPrefix: 'page.root' });
    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <RegionsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <RegionsTable />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
