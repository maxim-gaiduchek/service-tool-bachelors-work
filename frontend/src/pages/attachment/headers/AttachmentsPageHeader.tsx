import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useAttachmentCreationModal } from 'features/domain/attachment';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

export const AttachmentsPageHeader: React.FC = () => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.root.header',
    });

    const {
        modal: attachmentCreationModal,
        show: showAttachmentCreationModal,
    } = useAttachmentCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
                extra={
                    <GuardedButton
                            roles={UNIT_MANAGEMENT_ROLES}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showAttachmentCreationModal}
                        >
                            {t('addButton')}
                        </GuardedButton>
                }
            />
            {attachmentCreationModal}
        </>
    );
};
