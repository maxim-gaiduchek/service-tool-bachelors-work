import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { AttachmentsPageHeader } from 'pages/attachment/headers';

import { useSearch } from 'features/search';

import {
    AttachmentsFilter,
    AttachmentsSortVariant,
    AttachmentsTable,
    useAttachmentFiltering,
} from 'features/domain/attachment';

export const AttachmentsPage: React.FC = () => {
    const filteringConfig = useAttachmentFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<AttachmentsSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation('attachment', { keyPrefix: 'page.root' });

    return (
        <>
            <DocumentTitle path={[t('title')]} />
            <AttachmentsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <AttachmentsFilter filteringConfig={filteringConfig} />
                <AttachmentsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </>
    );
};
