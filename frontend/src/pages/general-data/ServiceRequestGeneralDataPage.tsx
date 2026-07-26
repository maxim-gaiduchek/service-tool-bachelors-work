import React from 'react';

import { AppstoreOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { Tabs, TabsProps } from 'antd';
import { ServiceRequestStatusesTable } from 'features/domain/service-request-status';
import { ServiceRequestTypesTable } from 'features/domain/service-request-type';
import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { ServiceRequestGeneralDataPageHeader } from './headers';

export const ServiceRequestGeneralDataPage: React.FC = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const activeKey =
        (searchParams.get('type') as
            | 'service-statuses'
            | 'service-types'
            | undefined) ?? 'service-statuses';

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.general.root';

    const handleTabChange = (key: string) => {
        setSearchParams((prev) => {
            const params = new URLSearchParams(prev);
            params.set('type', key);
            return params;
        });
    };

    const items: TabsProps['items'] = [
        {
            key: 'service-statuses',
            icon: <CheckCircleOutlined />,
            label: t(`${ns}.serviceRequestStatus.title`),
            children: <ServiceRequestStatusesTable />,
        },
        {
            key: 'service-types',
            icon: <AppstoreOutlined />,
            label: t(`${ns}.serviceRequestType.title`),
            children: <ServiceRequestTypesTable />,
        },
    ];
    const title = items?.find((item) => item.key === activeKey)?.label;

    return (
        <StretchedFlex vertical byWidth style={{ padding: 24 }}>
            <DocumentTitle
                path={[
                    title ? (title as string) : undefined,
                    t(`${ns}.generalTitle`),
                ]}
            />
            <ServiceRequestGeneralDataPageHeader />
            <Tabs
                items={items}
                size="large"
                activeKey={activeKey}
                onChange={handleTabChange}
            />
        </StretchedFlex>
    );
};
