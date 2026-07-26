import React from 'react';

import {
    CalendarOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
} from '@ant-design/icons';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers/card';

interface ForkliftComponentGeneralInfoCardProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentGeneralInfoCard: React.FC<
    ForkliftComponentGeneralInfoCardProps
> = ({ forkliftComponent }) => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail.general';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <NumberOutlined />,
            title: `${t(`${ns}.serialNumber`)}:`,
            value: forkliftComponent.serialNumber,
        },
        {
            icon: <TagOutlined />,
            title: `${t(`${ns}.model`)}:`,
            value: forkliftComponent.model,
        },
        {
            icon: <CalendarOutlined />,
            title: `${t(`${ns}.yearOfProduction`)}:`,
            value: forkliftComponent.yearOfProduction,
        },
        {
            icon: <FileTextOutlined />,
            title: `${t(`${ns}.description`)}:`,
            value: forkliftComponent.description || '-',
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<InfoCircleOutlined />}
            listItems={items}
        />
    );
};
