import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { useSearch } from 'features/search';

import {
    ContactPeopleFilter,
    ContactPeopleSortVariant,
    ContactPeopleTable,
    useContactPersonFiltering,
} from 'features/domain/contact-person';

import { ContactPeoplePageHeader } from './headers';

export const ContactPeoplePage = () => {
    const filteringConfig = useContactPersonFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<ContactPeopleSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation('contactPerson', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <ContactPeoplePageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <ContactPeopleFilter filteringConfig={filteringConfig} />
                <ContactPeopleTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
