import React from 'react';

import { FileAddOutlined } from '@ant-design/icons';
import { Space, Typography } from 'antd';
import { UnitDto } from 'features/domain/unit';
import { useUnitDocumentCreationModal } from 'features/domain/unit/document';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { StretchedFlex } from 'components/containers';

interface UnitDocumentsTableHeaderProps {
    unit: UnitDto;
}

export const UnitDocumentsTableHeader: React.FC<
    UnitDocumentsTableHeaderProps
> = ({ unit }) => {
    const { t } = useTranslation();
    const ns = 'unit.page.detail.document.table.header';

    const {
        modal: unitDocumentCreationModal,
        show: showUnitDocumentCreationModal,
    } = useUnitDocumentCreationModal({ unit });

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
            <Space size="middle">
                <GuardedButton
                    roles={[
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_MANAGER',
                        'ROLE_SERVICE_COORDINATOR',
                    ]}
                    type="primary"
                    icon={<FileAddOutlined />}
                    onClick={showUnitDocumentCreationModal}
                >
                    {t(`${ns}.addButton`)}
                </GuardedButton>
            </Space>
            {unitDocumentCreationModal}
        </StretchedFlex>
    );
};
