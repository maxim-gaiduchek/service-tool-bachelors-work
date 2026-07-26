import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    EnvironmentOutlined,
    FileTextOutlined,
    GlobalOutlined,
    HomeOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { CompanyLink } from 'features/domain/company';
import { LocationDto } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { GridContainer } from 'components/containers';
import { InfoCard, InfoCardProps } from 'components/containers/card';
import { DeletedStatus } from 'components/text';

interface LocationDetailsContainerProps {
    location: LocationDto;
}

export const LocationDetailsContainer: React.FC<
    LocationDetailsContainerProps
> = ({
    location: { deleted, region, company, name, address, description },
}) => {
    const { t } = useTranslation();
    const ns = 'location.page.detail.general';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t(`${ns}.name`)}:`,
            value: <DeletedStatus deleted={deleted}>{name}</DeletedStatus>,
        },
        {
            icon: <GlobalOutlined />,
            title: `${t(`${ns}.region`)}:`,
            value: <RegionLink region={region} />,
        },
        {
            icon: <HomeOutlined />,
            title: `${t(`${ns}.company`)}:`,
            value: <CompanyLink company={company} />,
        },
        {
            icon: <EnvironmentOutlined />,
            title: `${t(`${ns}.address`)}:`,
            value: address || '-',
        },
        {
            icon: <FileTextOutlined />,
            title: `${t(`${ns}.description`)}:`,
            value: description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t(`${ns}.status`)}:`,
            value: <DeletedStatus deleted={deleted} />,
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
