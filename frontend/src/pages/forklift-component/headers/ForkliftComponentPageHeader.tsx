import React from 'react';

import { EditOutlined, FileAddOutlined, FireOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    ForkliftComponentDto,
    useForkliftComponentUpdateModal,
} from 'features/domain/forklift-component';
import {
    useEmergencyServiceRequestCreationModal,
    useServiceRequestCreationModal,
} from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface ForkliftComponentPageHeaderProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentPageHeader: React.FC<
    ForkliftComponentPageHeaderProps
> = ({ forkliftComponent }) => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail.header';

    const {
        modal: forkliftComponentUpdateModal,
        show: showForkliftComponentComponentUpdateModal,
    } = useForkliftComponentUpdateModal({
        forkliftComponent,
    });

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal({ defaultUnits: [forkliftComponent] });

    const {
        modal: emergencyServiceRequestCreationModal,
        show: showEmergencyServiceRequestCreationModal,
    } = useEmergencyServiceRequestCreationModal({
        defaultUnits: [forkliftComponent],
    });

    return (
        <PageHeader
            title={t(
                `${forkliftComponent.model} #${forkliftComponent.serialNumber}`,
            )}
            path
            pathTitle={t(
                `${forkliftComponent.model} #${forkliftComponent.serialNumber}`,
            )}
            extra={
                <Space vertical size="middle" align="end">
                    <Space size="middle">
                        <GuardedButton
                            roles={[
                                'ROLE_ADMIN',
                                'ROLE_SERVICE_MANAGER',
                                'ROLE_SERVICE_COORDINATOR',
                            ]}
                            icon={<EditOutlined />}
                            onClick={showForkliftComponentComponentUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        {forkliftComponentUpdateModal}
                    </Space>
                    <Space size="middle">
                        <GuardedButton
                            roles={[
                                'ROLE_ADMIN',
                                'ROLE_COMPANY_CONTACT_PERSON',
                            ]}
                            icon={<FileAddOutlined />}
                            onClick={showServiceRequestCreationModal}
                            type="primary"
                        >
                            {t(`${ns}.createServiceRequestButton`)}
                        </GuardedButton>
                        <GuardedButton
                            roles={[
                                'ROLE_ADMIN',
                                'ROLE_COMPANY_CONTACT_PERSON',
                            ]}
                            icon={<FireOutlined />}
                            onClick={showEmergencyServiceRequestCreationModal}
                            danger
                        >
                            {t(`${ns}.createEmergenceServiceRequestButton`)}
                        </GuardedButton>
                        {serviceRequestCreationModal}
                        {emergencyServiceRequestCreationModal}
                    </Space>
                </Space>
            }
        />
    );
};
