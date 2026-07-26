import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { RegionDto } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { GridContainer } from 'components/containers';
import { InfoCard, InfoCardProps } from 'components/containers/card';
import { DeletedStatus } from 'components/text';

interface RegionDetailsContainerProps {
    region: RegionDto;
}

export const RegionDetailsContainer: React.FC<RegionDetailsContainerProps> = ({
    region,
}) => {
    const { t } = useTranslation();
    const ns = 'region.page.detail.general';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t(`${ns}.name`)}:`,
            value: (
                <DeletedStatus deleted={region.deleted}>
                    {region.name}
                </DeletedStatus>
            ),
        },
        {
            icon: <FileTextOutlined />,
            title: `${t(`${ns}.description`)}:`,
            value: region.description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t(`${ns}.status`)}:`,
            value: <DeletedStatus deleted={region.deleted} />,
        },
    ];

    return (
        <GridContainer
            rows={[
                {
                    key: 'main',
                    cols: [
                        {
                            key: 'info',
                            items: [
                                {
                                    key: 'detail-info',
                                    children: (
                                        <InfoCard
                                            title={t(`${ns}.title`)}
                                            icon={<InfoCircleOutlined />}
                                            listItems={items}
                                        />
                                    ),
                                },
                            ],
                        },
                    ],
                },
            ]}
        />
    );
};
