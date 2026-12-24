import React from 'react';

import { EditOutlined, FileAddOutlined, FireOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    useEmergencyServiceRequestCreationModal,
    useServiceRequestCreationModal,
} from 'features/domain/service-request';
import {
    TruckCopyButton,
    TruckDto,
    useTruckUpdateModal,
} from 'features/domain/truck';
import { formatUnitTitle } from 'features/domain/unit';
import {
    SERVICE_REQUEST_CREATION_ROLES,
    UNIT_MANAGEMENT_ROLES,
} from 'features/domain/user';

interface TruckPageHeaderProps {
    truck: TruckDto;
}

export const TruckPageHeader: React.FC<TruckPageHeaderProps> = ({ truck }) => {
    const { t } = useTranslation('truck', { keyPrefix: 'page.detail.header' });

    const { modal: truckUpdateModal, show: showTruckUpdateModal } =
        useTruckUpdateModal({ truck });

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal({ defaultUnits: [truck] });

    const {
        modal: emergencyServiceRequestCreationModal,
        show: showEmergencyServiceRequestCreationModal,
    } = useEmergencyServiceRequestCreationModal({
        defaultUnits: [truck],
    });

    return (
        <>
            <PageHeader
                title={formatUnitTitle(truck)}
                path
                pathTitle={formatUnitTitle(truck)}
                extra={
                    <>
                        <GuardedButton
                            roles={UNIT_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showTruckUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <TruckCopyButton truck={truck}>
                            {t('copyButton')}
                        </TruckCopyButton>
                        <GuardedButton
                            roles={SERVICE_REQUEST_CREATION_ROLES}
                            icon={<FileAddOutlined />}
                            onClick={showServiceRequestCreationModal}
                            type="primary"
                        >
                            {t('createServiceRequestButton')}
                        </GuardedButton>
                        <GuardedButton
                            roles={SERVICE_REQUEST_CREATION_ROLES}
                            icon={<FireOutlined />}
                            onClick={showEmergencyServiceRequestCreationModal}
                            danger
                        >
                            {t('createEmergenceServiceRequestButton')}
                        </GuardedButton>
                    </>
                }
            />
            {truckUpdateModal}
            {serviceRequestCreationModal}
            {emergencyServiceRequestCreationModal}
        </>
    );
};
