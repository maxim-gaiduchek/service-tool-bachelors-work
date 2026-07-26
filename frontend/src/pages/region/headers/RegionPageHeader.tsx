import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    RegionDeleteButton,
    RegionDto,
    useRegionUpdateModal,
} from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface RegionPageHeaderProps {
    region: RegionDto;
}

export const RegionPageHeader: React.FC<RegionPageHeaderProps> = ({
    region,
}) => {
    const { t } = useTranslation();
    const ns = 'region.page.detail.header';

    const { modal: regionUpdateModal, show: showRegionUpdateModal } =
        useRegionUpdateModal({ region });

    return (
        <>
            <PageHeader
                title={region.name}
                path
                pathTitle={region.name}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            icon={<EditOutlined />}
                            onClick={showRegionUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        <RegionDeleteButton region={region}>
                            {t(`${ns}.deleteButton`)}
                        </RegionDeleteButton>
                    </Space>
                }
            />
            {regionUpdateModal}
        </>
    );
};
