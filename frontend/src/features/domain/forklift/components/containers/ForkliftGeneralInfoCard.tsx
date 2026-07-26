import React from 'react';

import {
    CalendarOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
} from '@ant-design/icons';
import { ForkliftDto } from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers/card';

interface ForkliftGeneralInfoCardProps {
    forklift: ForkliftDto;
}

export const ForkliftGeneralInfoCard: React.FC<
    ForkliftGeneralInfoCardProps
> = ({ forklift }) => {
    const { t } = useTranslation();
    const ns = 'forklift.page.detail.general';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <NumberOutlined />,
            title: `${t(`${ns}.serialNumber`)}:`,
            value: forklift.serialNumber,
        },
        {
            icon: <TagOutlined />,
            title: `${t(`${ns}.model`)}:`,
            value: forklift.model,
        },
        {
            icon: <CalendarOutlined />,
            title: `${t(`${ns}.yearOfProduction`)}:`,
            value: forklift.yearOfProduction,
        },
        {
            icon: <FileTextOutlined />,
            title: `${t(`${ns}.description`)}:`,
            value: forklift.description || '-',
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
