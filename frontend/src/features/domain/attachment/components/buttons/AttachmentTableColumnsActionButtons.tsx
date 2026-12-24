import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import {
    AttachmentDto,
    useAttachmentUpdateModal,
} from 'features/domain/attachment';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

import { AttachmentCopyButton } from './AttachmentCopyButton';
import { AttachmentDeleteButton } from './AttachmentDeleteButton';

interface AttachmentTableColumnsActionButtonsProps {
    attachment: AttachmentDto;
}

export const AttachmentTableColumnsActionButtons: React.FC<
    AttachmentTableColumnsActionButtonsProps
> = ({ attachment }) => {
    const { modal: attachmentUpdateModal, show: showAttachmentUpdateModal } =
        useAttachmentUpdateModal({ attachment });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={UNIT_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showAttachmentUpdateModal}
            />
            <AttachmentCopyButton attachment={attachment} />
            <AttachmentDeleteButton attachment={attachment} />
            {attachmentUpdateModal}
        </TableActions>
    );
};
