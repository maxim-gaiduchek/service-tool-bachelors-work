import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    RegionDeleteButton,
    RegionDto,
    useRegionUpdateModal,
} from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface RegionPageHeaderProps {
    region: RegionDto;
}

export const RegionPageHeader: React.FC<RegionPageHeaderProps> = ({
    region,
}) => {
    const { t } = useTranslation('region', { keyPrefix: 'page.detail.header' });

    const { modal: regionUpdateModal, show: showRegionUpdateModal } =
        useRegionUpdateModal({ region });

    return (
        <>
            <PageHeader
                title={region.name}
                path
                pathTitle={region.name}
                extra={
                    <>
                        <GuardedButton
                            roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showRegionUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <RegionDeleteButton region={region}>
                            {t('deleteButton')}
                        </RegionDeleteButton>
                    </>
                }
            />
            {regionUpdateModal}
        </>
    );
};
