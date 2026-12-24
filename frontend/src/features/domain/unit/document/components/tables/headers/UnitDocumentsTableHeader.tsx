import React from 'react';

import { FileAddOutlined, FileOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { UnitDto } from 'features/domain/unit';
import { useUnitDocumentCreationModal } from 'features/domain/unit/document';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface UnitDocumentsTableHeaderProps {
    unit: UnitDto;
}

export const UnitDocumentsTableHeader: React.FC<
    UnitDocumentsTableHeaderProps
> = ({ unit }) => {
    const { t } = useTranslation('unit', {
        keyPrefix: 'page.detail.document.table.header',
    });

    const {
        modal: unitDocumentCreationModal,
        show: showUnitDocumentCreationModal,
    } = useUnitDocumentCreationModal({ unit });

    return (
        <>
            <SectionHeader
                title={t('title')}
                icon={<FileOutlined />}
                extra={
                    <GuardedButton
                        roles={UNIT_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<FileAddOutlined />}
                        onClick={showUnitDocumentCreationModal}
                    >
                        {t('addButton')}
                    </GuardedButton>
                }
            />
            {unitDocumentCreationModal}
        </>
    );
};
