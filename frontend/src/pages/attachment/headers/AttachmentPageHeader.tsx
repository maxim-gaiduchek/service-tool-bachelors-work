import React from 'react';

import { EditOutlined, FileAddOutlined, FireOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    AttachmentCopyButton,
    AttachmentDto,
    useAttachmentUpdateModal,
} from 'features/domain/attachment';
import {
    useEmergencyServiceRequestCreationModal,
    useServiceRequestCreationModal,
} from 'features/domain/service-request';
import { formatUnitTitle } from 'features/domain/unit';
import {
    SERVICE_REQUEST_CREATION_ROLES,
    UNIT_MANAGEMENT_ROLES,
} from 'features/domain/user';

interface AttachmentPageHeaderProps {
    attachment: AttachmentDto;
}

export const AttachmentPageHeader: React.FC<AttachmentPageHeaderProps> = ({
    attachment,
}) => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.detail.header',
    });

    const { modal: attachmentUpdateModal, show: showAttachmentUpdateModal } =
        useAttachmentUpdateModal({
            attachment,
        });

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal({ defaultUnits: [attachment] });

    const {
        modal: emergencyServiceRequestCreationModal,
        show: showEmergencyServiceRequestCreationModal,
    } = useEmergencyServiceRequestCreationModal({
        defaultUnits: [attachment],
    });

    return (
        <>
            <PageHeader
                title={formatUnitTitle(attachment)}
                path
                pathTitle={formatUnitTitle(attachment)}
                extra={
                    <>
                        <GuardedButton
                            roles={UNIT_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showAttachmentUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <AttachmentCopyButton attachment={attachment}>
                            {t('copyButton')}
                        </AttachmentCopyButton>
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
            {attachmentUpdateModal}
            {serviceRequestCreationModal}
            {emergencyServiceRequestCreationModal}
        </>
    );
};
