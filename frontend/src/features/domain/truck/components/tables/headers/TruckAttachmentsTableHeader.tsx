import React from 'react';

import { PlusOutlined, ToolOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { ignoreRequestError } from 'features/errors';

import {
    AttachmentDto,
    useAttachmentTableSelectModal,
} from 'features/domain/attachment';
import {
    TruckDto,
    useAttachAttachmentsToTruckUpdateMutation,
} from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface TruckAttachmentsTableHeaderProps {
    truck: TruckDto;
}

export const TruckAttachmentsTableHeader: React.FC<
    TruckAttachmentsTableHeaderProps
> = ({ truck }) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('truck', {
        keyPrefix: 'page.detail.attachment.table.header',
    });
    const { mutateAsync: attachAttachmentsToTruck } =
        useAttachAttachmentsToTruckUpdateMutation({
            errorTitle: () =>
                t('action.add.error', {
                    serialNumber: truck.serialNumber,
                }),
        });

    const onAttachmentsSelect = async (values: AttachmentDto[]) => {
        const attachmentIdDtos = values.map((attachmentDto) => ({
            id: attachmentDto.id,
        }));
        return attachAttachmentsToTruck({
            id: truck.id,
            entity: { attachments: attachmentIdDtos },
        })
            .then(() => {
                notification.success({
                    description: t('action.add.success', {
                        serialNumber: truck.serialNumber,
                    }),
                });
            })
            .catch(ignoreRequestError);
    };

    const {
        modal: attachmentTableSelectModal,
        show: showAttachmentTableSelectModal,
    } = useAttachmentTableSelectModal({
        values: truck.attachments,
        onSelect: onAttachmentsSelect,
    });

    return (
        <>
            <SectionHeader
                title={t('title')}
                icon={<ToolOutlined />}
                extra={
                    <GuardedButton
                        roles={UNIT_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<PlusOutlined />}
                        onClick={showAttachmentTableSelectModal}
                    >
                        {t('action.add.button')}
                    </GuardedButton>
                }
            />
            {attachmentTableSelectModal}
        </>
    );
};
