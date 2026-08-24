import React from 'react';

import { TruckOutlined } from '@ant-design/icons';
import { ForkliftLink } from 'features/domain/forklift';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ForkliftComponentForkliftInfoCardProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentForkliftInfoCard: React.FC<
    ForkliftComponentForkliftInfoCardProps
> = ({ forkliftComponent: { forklift } }) => {
    const { t } = useTranslation('default', {
        keyPrefix: 'forkliftComponent.page.detail.forklift',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <TruckOutlined />,
            title: `${t('forklift')}:`,
            value: forklift ? <ForkliftLink forklift={forklift} /> : '-',
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<TruckOutlined />}
            listItems={items}
        />
    );
};
