import { RegionsTable } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { RegionsPageHeader } from './headers';

export const RegionsPage = () => {
    const { t } = useTranslation();
    const ns = 'region.page.root';
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <RegionsPageHeader />
            <RegionsTable />
        </StretchedFlex>
    );
};
