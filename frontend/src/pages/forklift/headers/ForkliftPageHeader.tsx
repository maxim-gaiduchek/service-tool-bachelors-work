import React from 'react';

import { EditOutlined, FileAddOutlined, FireOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { ForkliftDto, useForkliftUpdateModal } from 'features/domain/forklift';
import {
    useEmergencyServiceRequestCreationModal,
    useServiceRequestCreationModal,
} from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface ForkliftPageHeaderProps {
    forklift: ForkliftDto;
}

export const ForkliftPageHeader: React.FC<ForkliftPageHeaderProps> = ({
    forklift,
}) => {
    const { t } = useTranslation();
    const ns = 'forklift.page.detail.header';

    const { modal: forkliftUpdateModal, show: showForkliftUpdateModal } =
        useForkliftUpdateModal({ forklift });

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal({ defaultUnits: [forklift] });

    const {
        modal: emergencyServiceRequestCreationModal,
        show: showEmergencyServiceRequestCreationModal,
    } = useEmergencyServiceRequestCreationModal({
        defaultUnits: [forklift],
    });

    return (
        <PageHeader
            title={t(`${forklift.model} #${forklift.serialNumber}`)}
            path
            pathTitle={t(`${forklift.model} #${forklift.serialNumber}`)}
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
                            onClick={showForkliftUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        {forkliftUpdateModal}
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
