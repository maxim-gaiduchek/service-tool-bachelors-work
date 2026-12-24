import React from 'react';

import { AppstoreOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { Tabs, TabsProps } from 'antd';
import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router-dom';

import { DocumentTitle } from 'components/meta';

import { ServiceRequestStatusesTable } from 'features/domain/service-request-status';
import { ServiceRequestTypesTable } from 'features/domain/service-request-type';

import { ServiceRequestGeneralDataPageHeader } from './headers';

export const ServiceRequestGeneralDataPage: React.FC = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const activeKey =
        (searchParams.get('type') as
            'service-statuses' | 'service-types' | undefined) ??
        'service-statuses';

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.general.root',
    });

    const handleTabChange = (key: string) => {
        setSearchParams(
            (prev) => {
                const params = new URLSearchParams(prev);
                params.set('type', key);
                return params;
            },
            { replace: true },
        );
    };

    const items: TabsProps['items'] = [
        {
            key: 'service-statuses',
            icon: <CheckCircleOutlined />,
            label: t('serviceRequestStatus.title'),
            children: <ServiceRequestStatusesTable />,
        },
        {
            key: 'service-types',
            icon: <AppstoreOutlined />,
            label: t('serviceRequestType.title'),
            children: <ServiceRequestTypesTable />,
        },
    ];

    return (
        <>
            <DocumentTitle path={[t('title')]} />
            <ServiceRequestGeneralDataPageHeader />
            <Tabs
                items={items}
                size="large"
                activeKey={activeKey}
                onChange={handleTabChange}
            />
        </>
    );
};
