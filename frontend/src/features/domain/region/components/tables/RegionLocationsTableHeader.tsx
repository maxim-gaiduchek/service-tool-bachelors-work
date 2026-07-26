import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Button, Space, Typography } from 'antd';
import { useLocationCreationModal } from 'features/domain/location';
import { RegionDto } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

interface RegionLocationsTableHeaderProps {
    region: RegionDto;
}

export const RegionLocationsTableHeader: React.FC<
    RegionLocationsTableHeaderProps
> = ({ region }) => {
    const { t } = useTranslation();
    const ns = 'region.page.detail.location.table.header';

    const {
        modal: locationCreationModal,
        show: showLocationCreationModal,
    } = useLocationCreationModal({ defaultRegion: region });

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
            <Space size="middle">
                <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={showLocationCreationModal}
                >
                    {t(`${ns}.addButton`)}
                </Button>
            </Space>
            {locationCreationModal}
        </StretchedFlex>
    );
};
