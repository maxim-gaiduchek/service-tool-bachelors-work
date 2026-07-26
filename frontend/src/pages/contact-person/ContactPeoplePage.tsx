import {
    ContactPeopleFilter,
    ContactPeopleSortVariant,
    ContactPeopleTable,
    useContactPersonFiltering,
} from 'features/domain/contact-person';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { ContactPeoplePageHeader } from './headers';

export const ContactPeoplePage = () => {
    const filteringConfig = useContactPersonFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<ContactPeopleSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation();
    const ns = 'contactPerson.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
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
